package com.lalampah.display.data.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import android.util.Log
import androidx.annotation.RawRes
import com.lalampah.display.R
import com.lalampah.display.data.model.HalteStop
import kotlinx.coroutines.*
import java.io.File
import java.util.Locale

class TransitAnnouncementManager(private val context: Context) : TextToSpeech.OnInitListener {

    private val tag = "LalampahAudio"
    private var tts: TextToSpeech? = null
    private var isTtsReady = false
    private var activeMediaPlayer: MediaPlayer? = null
    private var announcementJob: Job? = null
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager

    private var currentDeferred: CompletableDeferred<Unit>? = null
    private var maleIndonesianVoice: Voice? = null
    private var maleEnglishVoice: Voice? = null

    init {
        try {
            val dir = File("/sdcard/Lalampah/anthems")
            if (!dir.exists()) {
                dir.mkdirs()
            }
            context.getExternalFilesDir("anthems")?.mkdirs()
        } catch (e: Exception) {
            Log.e(tag, "Failed to create anthems folder: ${e.message}")
        }

        try {
            tts = TextToSpeech(context.applicationContext, this)
        } catch (e: Exception) {
            Log.e(tag, "TTS init error: ${e.message}")
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            Log.d(tag, "TextToSpeech initialized successfully")
            val result = tts?.setLanguage(Locale("id", "ID"))
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                Log.w(tag, "id-ID not directly available, using default locale")
                tts?.setLanguage(Locale.getDefault())
            }

            // Find authoritative Male Voices for Indonesian and English
            try {
                val availableVoices = tts?.voices
                maleIndonesianVoice = availableVoices?.firstOrNull { voice ->
                    val isIndo = voice.locale.language.equals("id", ignoreCase = true) ||
                            voice.locale.language.equals("in", ignoreCase = true)
                    isIndo && (
                            voice.name.contains("male", ignoreCase = true) ||
                            voice.name.contains("#male", ignoreCase = true) ||
                            voice.name.contains("-dfz", ignoreCase = true) // Google TTS Indonesian male voice
                    )
                } ?: availableVoices?.firstOrNull { voice ->
                    val isIndo = voice.locale.language.equals("id", ignoreCase = true) ||
                            voice.locale.language.equals("in", ignoreCase = true)
                    isIndo && !voice.name.contains("female", ignoreCase = true)
                }

                maleEnglishVoice = availableVoices?.firstOrNull { voice ->
                    voice.locale.language.equals("en", ignoreCase = true) &&
                    (
                            voice.name.contains("male", ignoreCase = true) ||
                            voice.name.contains("#male", ignoreCase = true) ||
                            voice.name.contains("-iom", ignoreCase = true) ||
                            voice.name.contains("-sfg", ignoreCase = true) ||
                            voice.name.contains("-tpd", ignoreCase = true)
                    )
                } ?: availableVoices?.firstOrNull { voice ->
                    voice.locale.language.equals("en", ignoreCase = true) &&
                    !voice.name.contains("female", ignoreCase = true)
                }

                if (maleIndonesianVoice != null) {
                    Log.d(tag, "Selected Male Indonesian voice: ${maleIndonesianVoice?.name}")
                    tts?.voice = maleIndonesianVoice
                }
                if (maleEnglishVoice != null) {
                    Log.d(tag, "Selected Male English voice: ${maleEnglishVoice?.name}")
                }
            } catch (e: Exception) {
                Log.e(tag, "Voice selection error: ${e.message}")
            }

            // Natural public transit announcer pitch & cadence
            tts?.setSpeechRate(0.95f)
            tts?.setPitch(1.0f)
            isTtsReady = true

            tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    Log.d(tag, "TTS started speaking: $utteranceId")
                }

                override fun onDone(utteranceId: String?) {
                    Log.d(tag, "TTS finished speaking: $utteranceId")
                    currentDeferred?.complete(Unit)
                }

                override fun onError(utteranceId: String?) {
                    Log.e(tag, "TTS error on utterance: $utteranceId")
                    currentDeferred?.complete(Unit)
                }
            })
        } else {
            Log.e(tag, "TTS init failed with status: $status")
        }
    }

    private fun gainAudioFocus() {
        try {
            audioManager?.let { am ->
                @Suppress("DEPRECATION")
                am.requestAudioFocus(
                    null,
                    AudioManager.STREAM_MUSIC,
                    AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK
                )
                val currentVol = am.getStreamVolume(AudioManager.STREAM_MUSIC)
                val maxVol = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
                if (currentVol < maxVol * 0.5) {
                    am.setStreamVolume(AudioManager.STREAM_MUSIC, (maxVol * 0.85).toInt(), 0)
                }
            }
        } catch (e: Exception) {
            Log.e(tag, "Error gaining audio focus: ${e.message}")
        }
    }

    /**
     * Plays the authentic Anthem Chime first, followed by the
     * bilingual transit announcement:
     * 1. Bahasa Indonesia
     * 2. English
     */
    fun playAnthemAndBilingualAnnouncement(
        @RawRes chimeResId: Int,
        chimeKey: String,
        indonesiaText: String,
        englishText: String
    ) {
        Log.d(tag, "Starting Anthem & Bilingual Announcement: $chimeKey")
        announcementJob?.cancel()
        announcementJob = CoroutineScope(Dispatchers.Main).launch {
            try {
                stopMedia()
                tts?.stop()
                currentDeferred?.complete(Unit)

                gainAudioFocus()

                // 1. Play the authentic instrumental sound anthem
                playChimeAndWait(chimeResId, chimeKey)

                // 2. Breath pause
                delay(350)

                // 3. Announce in Bahasa Indonesia
                speakWithVoice(indonesiaText, Locale("id", "ID"), isEnglish = false, "ANN_ID")
                delay(400)

                // 4. Announce in English
                speakWithVoice(englishText, Locale.US, isEnglish = true, "ANN_EN")

            } catch (e: CancellationException) {
                Log.d(tag, "Announcement cancelled for new playback")
            } catch (e: Exception) {
                Log.e(tag, "Announcement playback error: ${e.message}", e)
            }
        }
    }

    fun playAnthemAndTrilingualAnnouncement(
        @RawRes chimeResId: Int,
        chimeKey: String,
        sundaText: String,
        indonesiaText: String,
        englishText: String
    ) {
        playAnthemAndBilingualAnnouncement(chimeResId, chimeKey, indonesiaText, englishText)
    }

    private suspend fun playChimeAndWait(@RawRes chimeResId: Int, chimeKey: String = "") {
        val chimeDeferred = CompletableDeferred<Unit>()
        try {
            val customFile = findCustomAudioFile(chimeKey)
            val player = if (customFile != null && customFile.exists()) {
                Log.d(tag, "Playing custom anthem file: ${customFile.absolutePath}")
                MediaPlayer().apply {
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .build()
                    )
                    setDataSource(customFile.absolutePath)
                    prepare()
                }
            } else {
                Log.d(tag, "Playing bundled raw chime: $chimeResId")
                MediaPlayer.create(context, chimeResId)
            }

            if (player != null) {
                activeMediaPlayer = player
                player.setVolume(1.0f, 1.0f)
                player.setOnCompletionListener { mp ->
                    Log.d(tag, "Anthem chime playback completed")
                    mp.release()
                    if (activeMediaPlayer == mp) {
                        activeMediaPlayer = null
                    }
                    chimeDeferred.complete(Unit)
                }
                player.start()
                withTimeoutOrNull(6500) {
                    chimeDeferred.await()
                }
            } else {
                Log.w(tag, "Failed to create MediaPlayer for chime")
            }
        } catch (e: Exception) {
            Log.e(tag, "playChimeAndWait error: ${e.message}", e)
        }
    }

    private fun findCustomAudioFile(chimeKey: String): File? {
        if (chimeKey.isBlank()) return null
        val candidates = listOf(
            File("/sdcard/Lalampah/anthems/$chimeKey.mp3"),
            File("/sdcard/Lalampah/anthems/$chimeKey.ogg"),
            File("/sdcard/Lalampah/anthems/$chimeKey.wav"),
            File(context.getExternalFilesDir("anthems"), "$chimeKey.mp3"),
            File(context.getExternalFilesDir("anthems"), "$chimeKey.ogg"),
            File(context.getExternalFilesDir("anthems"), "$chimeKey.wav")
        )
        return candidates.firstOrNull { it.exists() && it.length() > 0 }
    }

    private suspend fun speakWithVoice(text: String, locale: Locale, isEnglish: Boolean, utteranceId: String) {
        if (!isTtsReady || tts == null) {
            Log.w(tag, "TTS is not ready yet, skipping")
            return
        }

        try {
            gainAudioFocus()
            tts?.setLanguage(locale)
            
            // Apply appropriate announcer voice
            val targetVoice = if (isEnglish) maleEnglishVoice else maleIndonesianVoice
            if (targetVoice != null) {
                tts?.voice = targetVoice
            }
            
            tts?.setSpeechRate(0.95f)
            tts?.setPitch(1.0f)

            val deferred = CompletableDeferred<Unit>()
            currentDeferred = deferred

            val params = Bundle()
            params.putString(TextToSpeech.Engine.KEY_PARAM_UTTERANCE_ID, utteranceId)
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, params, utteranceId)

            withTimeoutOrNull(8500) {
                deferred.await()
            }
        } catch (e: Exception) {
            Log.e(tag, "speakWithVoice error: ${e.message}", e)
        }
    }

    private suspend fun speakWithMaleVoice(text: String, locale: Locale, isEnglish: Boolean, utteranceId: String) {
        speakWithVoice(text, locale, isEnglish, utteranceId)
    }

    private fun getChimeKeyForStop(stop: HalteStop): String {
        return when (stop.chimeResId) {
            R.raw.chime_halo_halo_bandung -> "chime_halo_halo_bandung"
            R.raw.chime_es_lilin -> "chime_es_lilin"
            R.raw.chime_manuk_dadali -> "chime_manuk_dadali"
            R.raw.chime_angklung -> "chime_angklung"
            R.raw.chime_degung -> "chime_degung"
            else -> "chime_default"
        }
    }

    /**
     * Approaching Stop (< 300m)
     * Bilingual: Indonesia -> English
     */
    fun announceApproachingStop(stop: HalteStop) {
        val indonesia = "Pemberhentian selanjutnya di ${stop.name}. Bagi para penumpang yang akan turun, periksa kembali barang bawaan Anda."
        val english = "Next stop, ${stop.name}. For passengers departing, please check all personal belongings."

        playAnthemAndBilingualAnnouncement(stop.chimeResId, getChimeKeyForStop(stop), indonesia, english)
    }

    fun announceApproachingStop(halteName: String) {
        val indonesia = "Pemberhentian selanjutnya di $halteName. Bagi para penumpang yang akan turun, periksa kembali barang bawaan Anda."
        val english = "Next stop, $halteName. For passengers departing, please check all personal belongings."

        playAnthemAndBilingualAnnouncement(R.raw.chime_halo_halo_bandung, "chime_halo_halo_bandung", indonesia, english)
    }

    /**
     * Arrived at Stop
     * Bilingual: Indonesia -> English
     */
    fun announceArrivedAtStop(stop: HalteStop) {
        val indonesia = "Saat ini kita tiba di ${stop.name}. Terima kasih, pastikan tidak ada barang bawaan yang tertinggal."
        val english = "Arriving at ${stop.name}. Thank you, please take all personal belongings with you."

        playAnthemAndBilingualAnnouncement(stop.chimeResId, getChimeKeyForStop(stop), indonesia, english)
    }

    fun announceArrivedAtStop(halteName: String) {
        val indonesia = "Saat ini kita tiba di $halteName. Terima kasih, pastikan tidak ada barang bawaan yang tertinggal."
        val english = "Arriving at $halteName. Thank you, please take all personal belongings with you."

        playAnthemAndBilingualAnnouncement(R.raw.chime_degung, "chime_degung", indonesia, english)
    }

    /**
     * Driver Shift Handover Chime & Announcement
     */
    fun announceDriverShift(driverName: String, shiftName: String) {
        val isFemale = driverName.contains("Ibu", ignoreCase = true) ||
                driverName.contains("Siti", ignoreCase = true) ||
                driverName.contains("Nur", ignoreCase = true) ||
                driverName.contains("Dewi", ignoreCase = true) ||
                driverName.contains("Rina", ignoreCase = true)
        val titleId = if (isFemale) "Ibu" else "Bapak"
        val titleEn = if (isFemale) "Ms." else "Mr."

        val indonesia = "Halo para penumpang, saat ini pengemudi yang bertugas adalah $titleId $driverName. Selamat menikmati perjalanan Anda dan utamakan keselamatan."
        val english = "Hello passengers, currently on duty is your driver, $titleEn $driverName. Enjoy your journey and have a safe trip."

        playAnthemAndBilingualAnnouncement(R.raw.sunda_shift_chime, "sunda_shift_chime", indonesia, english)
    }

    /**
     * Plays a brief, pleasant transaction validator chime (0.4s Ding/Chime)
     * without voice, giving instant acoustic feedback to boarding passengers and driver
     */
    fun playPaymentSuccessChime() {
        CoroutineScope(Dispatchers.Main).launch {
            try {
                val player = MediaPlayer.create(context, R.raw.sunda_payment_chime)
                player?.apply {
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                            .build()
                    )
                    setVolume(0.85f, 0.85f)
                    setOnCompletionListener { mp ->
                        mp.release()
                    }
                    start()
                }
            } catch (e: Exception) {
                Log.e(tag, "playPaymentSuccessChime error: ${e.message}")
            }
        }
    }

    fun announcePaymentSuccess(passengerName: String? = null) {
        playPaymentSuccessChime()
    }

    private fun stopMedia() {
        try {
            activeMediaPlayer?.let {
                if (it.isPlaying) {
                    it.stop()
                }
                it.release()
            }
            activeMediaPlayer = null
        } catch (e: Exception) {
            Log.e(tag, "stopMedia error: ${e.message}")
        }
    }

    fun release() {
        try {
            announcementJob?.cancel()
            stopMedia()
            tts?.stop()
            tts?.shutdown()
        } catch (e: Exception) {
            Log.e(tag, "release error: ${e.message}")
        }
    }
}

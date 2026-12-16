package com.lalampah.display

import android.app.Application
import android.content.Intent
import android.util.Log
import kotlin.system.exitProcess

/**
 * Main Application Class with In-Vehicle Watchdog & Self-Healing Crash Recovery
 */
class LalampahDisplayApp : Application() {
    override fun onCreate() {
        super.onCreate()
        instance = this

        setupCrashWatchdog()
    }

    /**
     * Hardware watchdog: If any uncaught runtime exception occurs on the head unit,
     * it prevents the Android OS "App has stopped" dialog from freezing the bus screen,
     * and automatically relaunches MainActivity cleanly in < 1 second.
     */
    private fun setupCrashWatchdog() {
        val defaultHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            Log.e("LalampahWatchdog", "CRITICAL ONBOARD EXCEPTION on ${thread.name}: ${throwable.message}", throwable)
            try {
                val restartIntent = Intent(applicationContext, MainActivity::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                }
                applicationContext.startActivity(restartIntent)
            } catch (e: Exception) {
                Log.e("LalampahWatchdog", "Watchdog recovery failed: ${e.message}")
                defaultHandler?.uncaughtException(thread, throwable)
            }
            exitProcess(1)
        }
    }

    companion object {
        lateinit var instance: LalampahDisplayApp
            private set
    }
}

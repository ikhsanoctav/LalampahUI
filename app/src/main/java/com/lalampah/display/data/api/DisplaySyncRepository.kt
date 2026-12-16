package com.lalampah.display.data.api

import android.content.Context
import android.os.Build
import android.util.Log
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.lalampah.display.LalampahDisplayApp
import com.lalampah.display.data.model.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.UUID
import java.util.concurrent.TimeUnit

object DisplaySyncRepository {

    private const val PREFS_NAME = "lalampah_onboard_cache"
    private const val KEY_BUS_CACHE = "cached_bus_info"
    private const val KEY_TX_CACHE = "cached_transactions"
    private const val KEY_DRIVER_OVERRIDE = "cached_driver_override"
    private const val KEY_SHIFT_OVERRIDE = "cached_shift_override"
    private val gson = Gson()

    private fun getDefaultBaseUrl(): String {
        val isEmulator = Build.FINGERPRINT.startsWith("generic")
            || Build.FINGERPRINT.startsWith("unknown")
            || Build.FINGERPRINT.contains("sdk_")
            || Build.HARDWARE.contains("goldfish")
            || Build.HARDWARE.contains("ranchu")
            || Build.MODEL.contains("google_sdk")
            || Build.MODEL.contains("Emulator")
            || Build.MODEL.contains("Android SDK built for x86")
            || Build.MODEL.contains("Tablet")
            || Build.MANUFACTURER.contains("Genymotion")
            || (Build.BRAND.startsWith("generic") && Build.DEVICE.startsWith("generic"))
            || "google_sdk" == Build.PRODUCT
            || Build.PRODUCT.contains("sdk")

        return if (isEmulator) "http://10.0.2.2:8000/api/v1/" else "http://127.0.0.1:8000/api/v1/"
    }

    var baseUrl: String = getDefaultBaseUrl()
        set(value) {
            field = if (value.endsWith("/")) value else "$value/"
            initService()
        }

    private var apiService: DisplayApiService? = null

    private val _busInfo = MutableStateFlow(DummyTransitData.defaultBus)
    val busInfo = _busInfo.asStateFlow()

    private val _allBuses = MutableStateFlow<List<BusInfo>>(DummyTransitData.allBuses)
    val allBuses = _allBuses.asStateFlow()

    private val _transactions = MutableStateFlow<List<OnboardTransaction>>(DummyTransitData.initialTransactions)
    val transactions = _transactions.asStateFlow()

    private val _paymentEvent = MutableSharedFlow<PaymentNotificationEvent>(extraBufferCapacity = 5)
    val paymentEvent = _paymentEvent.asSharedFlow()

    private var lastKnownTicketId: Long = 0L
    private var activeDriverOverride: DriverProfile? = null
    private var activeShiftOverride: String? = null
    private val repositoryScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private var isProbing = false

    private val candidateUrls = listOf(
        "http://192.168.110.231:8000/api/v1/",
        "http://127.0.0.1:8000/api/v1/",
        "http://10.0.2.2:8000/api/v1/",
        "http://192.168.101.15:8000/api/v1/"
    )

    init {
        loadLocalCache()
        initService()
        repositoryScope.launch {
            syncAllBusesFromBackend()
        }
    }

    private fun loadLocalCache() {
        try {
            val app = LalampahDisplayApp.instance
            val prefs = app.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

            val cachedDriverJson = prefs.getString(KEY_DRIVER_OVERRIDE, null)
            if (!cachedDriverJson.isNullOrBlank()) {
                activeDriverOverride = gson.fromJson(cachedDriverJson, DriverProfile::class.java)
            }
            activeShiftOverride = prefs.getString(KEY_SHIFT_OVERRIDE, null)

            val cachedBusJson = prefs.getString(KEY_BUS_CACHE, null)
            if (!cachedBusJson.isNullOrBlank()) {
                val cachedBus = gson.fromJson(cachedBusJson, BusInfo::class.java)
                _busInfo.value = cachedBus
            } else if (activeDriverOverride != null) {
                _busInfo.value = DummyTransitData.getBusForDriver(activeDriverOverride!!)
            }

            val cachedTxJson = prefs.getString(KEY_TX_CACHE, null)
            if (!cachedTxJson.isNullOrBlank()) {
                val type = object : TypeToken<List<OnboardTransaction>>() {}.type
                val cachedList: List<OnboardTransaction> = gson.fromJson(cachedTxJson, type)
                if (cachedList.isNotEmpty()) {
                    _transactions.value = cachedList
                }
            }
            Log.d("DisplaySyncRepository", "Local cache loaded successfully (Offline-Ready)")
        } catch (e: Exception) {
            Log.e("DisplaySyncRepository", "Error loading local cache: ${e.message}")
        }
    }

    private fun persistLocalCache() {
        try {
            val app = LalampahDisplayApp.instance
            val prefs = app.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            prefs.edit().apply {
                putString(KEY_BUS_CACHE, gson.toJson(_busInfo.value))
                putString(KEY_TX_CACHE, gson.toJson(_transactions.value))
                if (activeDriverOverride != null) {
                    putString(KEY_DRIVER_OVERRIDE, gson.toJson(activeDriverOverride))
                }
                if (activeShiftOverride != null) {
                    putString(KEY_SHIFT_OVERRIDE, activeShiftOverride)
                }
                apply()
            }
        } catch (e: Exception) {
            Log.e("DisplaySyncRepository", "Error persisting local cache: ${e.message}")
        }
    }

    private fun initService() {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }
        val client = OkHttpClient.Builder()
            // In-vehicle hardware authorization token & device signature
            .addInterceptor { chain ->
                val original = chain.request()
                val requestWithAuth = original.newBuilder()
                    .header("X-Bus-Token", "LLP-TOKEN-D7812AB-SECURE")
                    .header("X-Device-Type", "ONBOARD_HEADUNIT")
                    .header("Accept", "application/json")
                    .build()
                chain.proceed(requestWithAuth)
            }
            .addInterceptor(logging)
            .connectTimeout(2, TimeUnit.SECONDS)
            .readTimeout(2, TimeUnit.SECONDS)
            .build()

        val retrofit = Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        apiService = retrofit.create(DisplayApiService::class.java)
    }

    private suspend fun autoProbeWorkingUrl(): Boolean {
        if (isProbing) return false
        isProbing = true
        return try {
            val probeClient = OkHttpClient.Builder()
                .connectTimeout(1, TimeUnit.SECONDS)
                .readTimeout(1, TimeUnit.SECONDS)
                .build()

            for (candidate in candidateUrls) {
                if (candidate == baseUrl) continue
                try {
                    val probeRetrofit = Retrofit.Builder()
                        .baseUrl(candidate)
                        .client(probeClient)
                        .addConverterFactory(GsonConverterFactory.create())
                        .build()
                    val probeService = probeRetrofit.create(DisplayApiService::class.java)
                    val res = probeService.getAllBuses()
                    if (res.isSuccessful && !res.body()?.data.isNullOrEmpty()) {
                        baseUrl = candidate
                        isProbing = false
                        return true
                    }
                } catch (_: Exception) {
                }
            }
            false
        } finally {
            isProbing = false
        }
    }

    /**
     * Sinkronisasi seluruh daftar armada bus & rute resmi secara langsung dari database lalampah-web
     */
    suspend fun syncAllBusesFromBackend(): Result<List<BusInfo>> {
        return try {
            val response = apiService?.getAllBuses()
            if (response != null && response.isSuccessful && response.body()?.data != null) {
                val dtoList = response.body()!!.data!!
                val mappedBuses = dtoList.map { dto ->
                    val routeStops = dto.route?.stops?.map {
                        HalteStop(
                            id = it.id,
                            name = it.name,
                            sequenceOrder = it.sequenceOrder,
                            latitude = it.latitude,
                            longitude = it.longitude,
                            hasShelter = it.hasShelter
                        )
                    } ?: DummyTransitData.tmb01Stops

                    val route = RouteInfo(
                        id = dto.route?.id ?: 1L,
                        code = dto.route?.code ?: "TMB-01",
                        name = dto.route?.name ?: "Koridor 1",
                        origin = dto.route?.origin ?: "Terminal Cibiru",
                        destination = dto.route?.destination ?: "Terminal Elang",
                        fare = dto.route?.fare ?: 5000L,
                        colorHex = dto.route?.colorHex ?: "#10B981",
                        stops = routeStops
                    )

                    BusInfo(
                        id = dto.id,
                        plateNumber = dto.plateNumber,
                        operatorName = dto.operatorName,
                        driverName = dto.driverName ?: "Pengemudi Lalampah",
                        driverId = dto.driverId ?: 1L,
                        currentShift = activeShiftOverride ?: "Shift 1 - Pagi (05:30 - 13:00)",
                        capacity = dto.capacity,
                        currentPassengers = dto.currentPassengers,
                        status = dto.status,
                        currentLat = dto.currentLat,
                        currentLng = dto.currentLng,
                        route = route
                    )
                }

                _allBuses.value = mappedBuses

                // Perbarui armada yang aktif jika terdaftar di database web
                val activeMatch = mappedBuses.find {
                    it.id == _busInfo.value.id || it.plateNumber.equals(_busInfo.value.plateNumber, ignoreCase = true)
                }
                if (activeMatch != null) {
                    _busInfo.value = activeMatch.copy(
                        driverName = activeDriverOverride?.name ?: activeMatch.driverName,
                        driverId = activeDriverOverride?.id ?: activeMatch.driverId,
                        currentShift = activeShiftOverride ?: activeMatch.currentShift
                    )
                }

                persistLocalCache()
                Result.success(mappedBuses)
            } else {
                Result.failure(Exception("HTTP error: ${response?.code()}"))
            }
        } catch (e: Exception) {
            autoProbeWorkingUrl()
            Result.failure(e)
        }
    }

    /**
     * Mendeteksi armada bus secara otomatis sesuai akun pengemudi yang login (Sinkron dengan database Dishub / Lalampah Web)
     */
    fun getBusForDriver(driver: DriverProfile): BusInfo {
        val nip = driver.nip.uppercase().trim()
        val name = driver.name.lowercase().trim()
        val buses = _allBuses.value
        val matched = buses.find { b ->
            b.driverId == driver.id ||
            b.driverName.equals(driver.name, ignoreCase = true) ||
            (nip.contains("001") && b.plateNumber.contains("7202")) ||
            (nip.contains("002") && b.plateNumber.contains("7812")) ||
            (nip.contains("003") && b.plateNumber.contains("7922")) ||
            (nip.contains("004") && b.plateNumber.contains("7101")) ||
            (nip.contains("005") && b.plateNumber.contains("7303")) ||
            (nip.contains("006") && b.plateNumber.contains("7404")) ||
            (name.contains("budi") && b.plateNumber.contains("7812")) ||
            (name.contains("hendra") && b.plateNumber.contains("7202")) ||
            (name.contains("suherman") && b.plateNumber.contains("7922")) ||
            (name.contains("wahyudi") && b.plateNumber.contains("7101")) ||
            (name.contains("mulyana") && b.plateNumber.contains("7303")) ||
            (name.contains("sutisna") && b.plateNumber.contains("7404"))
        }
        return (matched ?: DummyTransitData.getBusForDriver(driver)).copy(
            driverId = driver.id,
            driverName = driver.name,
            currentShift = driver.defaultShift
        )
    }

    /**
     * Polls the live backend for bus telemetry and checks if a new ticket was issued
     */
    suspend fun syncBusData(busId: Long = _busInfo.value.id): Result<BusInfo> {
        return try {
            val response = apiService?.getBusDetail(busId)
            if (response != null && response.isSuccessful && response.body()?.data != null) {
                val dto = response.body()!!.data!!

                // Fetch route stops if available
                val routeStops = dto.route?.stops?.map {
                    HalteStop(
                        id = it.id,
                        name = it.name,
                        sequenceOrder = it.sequenceOrder,
                        latitude = it.latitude,
                        longitude = it.longitude,
                        hasShelter = it.hasShelter
                    )
                } ?: DummyTransitData.tmb01Stops

                val route = RouteInfo(
                    id = dto.route?.id ?: 1L,
                    code = dto.route?.code ?: "TMB-01",
                    name = dto.route?.name ?: "Koridor 1 (Cibiru - Elang)",
                    origin = dto.route?.origin ?: "Terminal Cibiru",
                    destination = dto.route?.destination ?: "Terminal Elang",
                    fare = dto.route?.fare ?: 5000L,
                    colorHex = dto.route?.colorHex ?: "#10B981",
                    stops = routeStops
                )

                val updatedBus = BusInfo(
                    id = dto.id,
                    plateNumber = dto.plateNumber,
                    operatorName = dto.operatorName,
                    driverName = dto.driverName ?: activeDriverOverride?.name ?: "BUDI SANDRA",
                    driverId = dto.driverId ?: activeDriverOverride?.id ?: 7L,
                    currentShift = activeShiftOverride ?: "Shift 1 - Pagi (05:30 - 13:00)",
                    capacity = dto.capacity,
                    currentPassengers = dto.currentPassengers,
                    status = dto.status,
                    currentLat = dto.currentLat,
                    currentLng = dto.currentLng,
                    route = route
                )

                _busInfo.value = updatedBus

                // Map real tickets from web backend to OnboardTransaction list
                if (!dto.recentTickets.isNullOrEmpty()) {
                    val liveTransactions = dto.recentTickets.map { ticket ->
                        val rawTime = ticket.createdAt
                        val formattedTime = try {
                            val isoParser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).apply {
                                timeZone = TimeZone.getTimeZone("UTC")
                            }
                            val parsedDate = isoParser.parse(rawTime.take(19))
                            if (parsedDate != null) {
                                val timeFormat = SimpleDateFormat("HH:mm:ss", Locale("id", "ID")).apply {
                                    timeZone = TimeZone.getTimeZone("Asia/Jakarta")
                                }
                                timeFormat.format(parsedDate)
                            } else rawTime.takeLast(8)
                        } catch (e: Exception) {
                            rawTime.takeLast(8)
                        }

                        val rawMethod = ticket.paymentMethod
                        val cleanMethod = when {
                            rawMethod.contains("Transit", ignoreCase = true) -> "TRANSIT"
                            rawMethod.contains("Pelajar", ignoreCase = true) || rawMethod.contains("Siswa", ignoreCase = true) -> "PELAJAR"
                            rawMethod.contains("Lansia", ignoreCase = true) || rawMethod.contains("Disabilitas", ignoreCase = true) -> "GRATIS"
                            rawMethod.contains("Brizzi", ignoreCase = true) -> "TAP BRIZZI"
                            rawMethod.contains("Flazz", ignoreCase = true) -> "TAP FLAZZ"
                            rawMethod.contains("TapCash", ignoreCase = true) -> "TAP BNI"
                            rawMethod.contains("E-Money", ignoreCase = true) -> "TAP MANDIRI"
                            rawMethod.contains("Saldo", ignoreCase = true) -> "SALDO APP"
                            rawMethod.contains("Aplikasi", ignoreCase = true) -> "APP LALAMPAH"
                            rawMethod.contains("bjb", ignoreCase = true) -> "QRIS BJB"
                            rawMethod.contains("BCA", ignoreCase = true) -> "QRIS BCA"
                            rawMethod.contains("Mandiri", ignoreCase = true) -> "QRIS MANDIRI"
                            rawMethod.contains("GoPay", ignoreCase = true) -> "QRIS GOPAY"
                            rawMethod.contains("OVO", ignoreCase = true) -> "QRIS OVO"
                            rawMethod.contains("Dana", ignoreCase = true) -> "QRIS DANA"
                            rawMethod.contains("Shopee", ignoreCase = true) -> "QRIS SHOPEE"
                            rawMethod.contains("QRIS", ignoreCase = true) -> "QRIS DINAMIS"
                            else -> rawMethod.take(15)
                        }

                        val user = ticket.user
                        val isGuest = (user == null || ticket.userId == null || ticket.userId == 0L)
                        val passengerName = if (isGuest) "Pengguna Umum" else (user?.name ?: "Pengguna Umum")
                        val userIdentifier = if (isGuest) null else {
                            when {
                                !user?.username.isNullOrBlank() -> "@${user?.username}"
                                !user?.nip.isNullOrBlank() -> "NIP: ${user?.nip}"
                                user?.id != null -> "USER ID #${user.id}"
                                ticket.userId != null -> "USER ID #${ticket.userId}"
                                else -> null
                            }
                        }

                        OnboardTransaction(
                            id = "web-tx-${ticket.id}",
                            ticketCode = ticket.ticketCode,
                            passengerName = passengerName,
                            userIdentifier = userIdentifier,
                            isGuest = isGuest,
                            paymentMethod = cleanMethod,
                            fare = ticket.fare,
                            timestamp = formattedTime,
                            halteName = "Halte Alun-Alun Bandung",
                            status = "LUNAS"
                        )
                    }.sortedByDescending { it.id.removePrefix("web-tx-").toLongOrNull() ?: 0L }

                    _transactions.value = liveTransactions
                }

                // Check for new tickets to trigger payment success notification (Modal + Toast) in Real-Time
                val maxServerTicketId = dto.recentTickets?.maxOfOrNull { it.id } ?: 0L
                if (lastKnownTicketId == 0L) {
                    // Baseline initial launch
                    lastKnownTicketId = maxServerTicketId
                } else if (maxServerTicketId > lastKnownTicketId) {
                    val newTickets = dto.recentTickets
                        ?.filter { it.id > lastKnownTicketId }
                        ?.sortedBy { it.id }

                    newTickets?.forEach { ticket ->
                        val isGuest = (ticket.user == null || ticket.userId == null || ticket.userId == 0L)
                        val pName = if (isGuest) "Pengguna Umum" else (ticket.user?.name ?: "Pengguna Umum")
                        val event = PaymentNotificationEvent(
                            ticketCode = ticket.ticketCode,
                            passengerName = pName,
                            fare = ticket.fare,
                            paymentMethod = ticket.paymentMethod,
                            timestamp = ticket.createdAt,
                            newPassengerCount = dto.currentPassengers
                        )
                        _paymentEvent.emit(event)
                    }
                    lastKnownTicketId = maxServerTicketId
                }

                persistLocalCache()
                Result.success(updatedBus)
            } else {
                Result.failure(Exception("HTTP error: ${response?.code()}"))
            }
        } catch (e: Exception) {
            autoProbeWorkingUrl()
            Result.failure(e)
        }
    }

    /**
     * Helper to manually trigger payment event for demo & offline testing
     */
    fun triggerManualPayment(passengerName: String = "Siti Rahmawati", fare: Long = 5000L) {
        val current = _busInfo.value
        val newCount = (current.currentPassengers + 1).coerceAtMost(current.capacity)
        _busInfo.value = current.copy(currentPassengers = newCount)

        val methods = listOf("BCA", "GoPay", "Mandiri", "Dana", "OVO", "ShopeePay", "BJB")
        val randomMethod = methods.random()
        val ticketCode = "LLP-" + (1000..9999).random()
        val timeNow = SimpleDateFormat("HH:mm:ss", Locale("id", "ID")).format(Date())

        val isGuestSim = (0..3).random() == 0 // 25% chance of Pengguna Umum
        val simName = if (isGuestSim) "Pengguna Umum" else passengerName
        val simIdentifier = if (isGuestSim) null else "USER ID #${(101..999).random()}"

        val newTx = OnboardTransaction(
            id = UUID.randomUUID().toString(),
            ticketCode = ticketCode,
            passengerName = simName,
            userIdentifier = simIdentifier,
            isGuest = isGuestSim,
            paymentMethod = randomMethod,
            fare = fare,
            timestamp = timeNow,
            halteName = "Halte Alun-Alun Bandung",
            status = "LUNAS"
        )
        _transactions.value = listOf(newTx) + _transactions.value
        persistLocalCache()

        val event = PaymentNotificationEvent(
            ticketCode = ticketCode,
            passengerName = passengerName,
            fare = fare,
            paymentMethod = "QRIS $randomMethod",
            timestamp = "Baru Saja",
            newPassengerCount = newCount
        )
        _paymentEvent.tryEmit(event)

        // Asynchronously post to lalampah-web so the backend database & web dashboard update in true real-time
        repositoryScope.launch {
            try {
                val payload = "LALAMPAH-BUS:${current.id}:${current.plateNumber}:${current.route.code}:${current.route.origin}:${current.route.destination}:${fare}"
                apiService?.payBusBarcode(
                    PayBusBarcodeRequest(
                        barcodePayload = payload,
                        paymentMethod = "QRIS $randomMethod"
                    )
                )
                // Refresh immediately from backend
                syncBusData(current.id)
            } catch (e: Exception) {
                // Handled gracefully in offline mode
            }
        }
    }

    fun updatePassengerCount(newCount: Int) {
        val current = _busInfo.value
        val clamped = newCount.coerceIn(0, current.capacity)
        _busInfo.value = current.copy(currentPassengers = clamped)

        repositoryScope.launch {
            try {
                apiService?.syncOnboardData(
                    current.id,
                    OnboardSyncRequest(
                        currentPassengers = clamped
                    )
                )
            } catch (e: Exception) {
            }
        }
    }

    fun updateBusCoordinates(lat: Double, lng: Double) {
        val current = _busInfo.value
        _busInfo.value = current.copy(currentLat = lat, currentLng = lng)

        repositoryScope.launch {
            try {
                apiService?.syncOnboardData(
                    current.id,
                    OnboardSyncRequest(
                        latitude = lat,
                        longitude = lng
                    )
                )
            } catch (e: Exception) {
            }
        }
    }

    /**
     * Handover shift to a new driver on this bus (Auto-detects armada according to the driver)
     */
    fun handoverDriverShift(driver: DriverProfile, shiftName: String, targetBus: BusInfo? = null) {
        val current = _busInfo.value
        val busToAssign = targetBus ?: current
        activeDriverOverride = driver
        activeShiftOverride = shiftName
        _busInfo.value = busToAssign.copy(
            driverId = driver.id,
            driverName = driver.name,
            currentShift = shiftName,
            status = "active"
        )
        persistLocalCache()

        // Push driver shift handover to lalampah-web
        repositoryScope.launch {
            try {
                apiService?.syncOnboardData(
                    busToAssign.id,
                    OnboardSyncRequest(
                        driverId = driver.id,
                        driverName = driver.name,
                        driverNip = driver.nip,
                        status = "active"
                    )
                )

                syncBusData(busToAssign.id)
            } catch (e: Exception) {
                Log.w("DisplaySyncRepository", "Sync onboard handover: ${e.message}")
            }
        }
    }

    /**
     * Finish duty or set bus idle/depo
     */
    fun endDriverDuty() {
        val current = _busInfo.value
        _busInfo.value = current.copy(
            status = "idle",
            currentPassengers = 0
        )
        persistLocalCache()

        // Asynchronously push driver shift ending to lalampah-web
        repositoryScope.launch {
            try {
                apiService?.syncOnboardData(
                    current.id,
                    OnboardSyncRequest(
                        status = "idle",
                        currentPassengers = 0
                    )
                )
            } catch (e: Exception) {
            }
        }
    }
}

package com.lalampah.display.ui

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.lalampah.display.data.api.DisplaySyncRepository
import com.lalampah.display.data.audio.TransitAnnouncementManager
import com.lalampah.display.data.model.HalteStop
import com.lalampah.display.data.model.PaymentNotificationEvent
import com.lalampah.display.ui.components.*
import com.lalampah.display.ui.theme.SurfaceTint
import com.lalampah.display.utils.GeoUtils
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

@Composable
fun DisplayMainScreen() {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    // Audio & Speech announcement manager
    val announcementManager = remember { TransitAnnouncementManager(context) }
    DisposableEffect(Unit) {
        onDispose {
            announcementManager.release()
        }
    }

    // Bus & Telemetry State
    val busInfo by DisplaySyncRepository.busInfo.collectAsState()
    val transactions by DisplaySyncRepository.transactions.collectAsState()

    // Active Payment Notification
    var activePaymentEvent by remember { mutableStateOf<PaymentNotificationEvent?>(null) }

    // Next Stop & Route Progress State (persisted across rotation / recreation)
    var currentStopIndex by rememberSaveable { mutableIntStateOf(5) } // Default pointing to Halte Alun-Alun Bandung
    var simulatedDistanceMeters by rememberSaveable { mutableDoubleStateOf(250.0) }
    var isApproachingAnnouncementActive by rememberSaveable { mutableStateOf(false) }

    // Simulation Toolbar Visibility
    var isSimulationExpanded by remember { mutableStateOf(false) }

    // Driver Shift Handover Modal State (Opens immediately on fresh launch to verify driver on duty)
    var isDriverShiftModalVisible by remember { mutableStateOf(true) }

    val allStops = busInfo.route.stops
    val currentStop = if (currentStopIndex > 0 && currentStopIndex - 1 < allStops.size) allStops[currentStopIndex - 1] else null
    val nextStop = if (currentStopIndex < allStops.size) allStops[currentStopIndex] else allStops.lastOrNull()
    val subsequentStops = if (currentStopIndex + 1 < allStops.size) allStops.drop(currentStopIndex + 1) else emptyList()

    val estimatedMinutes = remember(simulatedDistanceMeters) {
        GeoUtils.estimateMinutes(simulatedDistanceMeters)
    }

    // Listen to real payment events from backend or manual trigger (Audio chime + Visual modal 3s auto-close + Native Toast)
    LaunchedEffect(Unit) {
        DisplaySyncRepository.paymentEvent.collect { event ->
            activePaymentEvent = event
            announcementManager.playPaymentSuccessChime()
            val fareFormatted = if (event.fare == 0L) "Gratis (Transit)" else "Rp " + NumberFormat.getNumberInstance(Locale("id", "ID")).format(event.fare)
            Toast.makeText(
                context,
                "💳 Pembayaran Masuk: $fareFormatted • ${event.passengerName}",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    // Adaptive Background Sync with Exponential Backoff (Energy & IoT SIM quota-efficient)
    LaunchedEffect(Unit) {
        var failureStreak = 0
        while (isActive) {
            val syncResult = DisplaySyncRepository.syncBusData(busInfo.id)
            if (syncResult.isSuccess) {
                failureStreak = 0
                delay(1000) // Fast 1.0s real-time heartbeat when connection is healthy
            } else {
                failureStreak++
                // Progressive backoff during tunnels / cellular dead-zones (2s -> 5s -> 10s)
                val backoff = when {
                    failureStreak < 3 -> 2000L
                    failureStreak < 6 -> 5000L
                    else -> 10000L
                }
                delay(backoff)
            }
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceTint)
    ) {
        val screenHeight = maxHeight
        val screenWidth = maxWidth
        val isCompactHeight = screenHeight < 500.dp
        val isSuperCompactHeight = screenHeight < 380.dp
        val isWideAspect = screenWidth.value / screenHeight.value.coerceAtLeast(1f) > 1.8f

        val outerPadding = if (isSuperCompactHeight) 6.dp else if (isCompactHeight) 10.dp else 14.dp
        val mainSpacing = if (isCompactHeight) 8.dp else 12.dp

        // Dynamic horizontal split weights adapt to device aspect ratio
        val leftWeight = if (isWideAspect) 0.33f else 0.36f
        val rightWeight = 1f - leftWeight

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(outerPadding)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(mainSpacing)
            ) {
                // 1. TOP HEADER: Fleet, Driver (Tap to Handover Shift), Time, GPS
                DriverHeaderBar(
                    bus = busInfo,
                    onDriverClick = {
                        val isBusInMotion = isApproachingAnnouncementActive && simulatedDistanceMeters > 50.0
                        if (isBusInMotion) {
                            Toast.makeText(
                                context,
                                "⚠️ Kunci Keselamatan: Kendaraan sedang melaju. Hentikan bus untuk serah terima tugas.",
                                Toast.LENGTH_SHORT
                            ).show()
                        } else {
                            isDriverShiftModalVisible = true
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                // 2. MAIN HORIZONTAL CONTENT (Landscape Split)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(mainSpacing)
                ) {
                    // LEFT COLUMN: Dynamic QRIS Section
                    QrisSection(
                        bus = busInfo,
                        modifier = Modifier
                            .fillMaxHeight()
                            .weight(leftWeight)
                    )

                    // RIGHT COLUMN: Next Stop Indicator, Live Transaction Log & Occupancy
                    Column(
                        modifier = Modifier
                            .fillMaxHeight()
                            .weight(rightWeight),
                        verticalArrangement = Arrangement.spacedBy(if (isCompactHeight) 6.dp else 10.dp)
                    ) {
                        // 1. Next Stop / Indikator Halte
                        NextStopIndicator(
                            currentStop = currentStop,
                            nextStop = nextStop,
                            subsequentStops = subsequentStops,
                            distanceMeters = simulatedDistanceMeters,
                            estimatedMinutes = estimatedMinutes,
                            isApproachingAnnouncementActive = isApproachingAnnouncementActive,
                            onHalteClick = {
                                isApproachingAnnouncementActive = true
                                nextStop?.let { announcementManager.announceApproachingStop(it) }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )

                        // 2. Live Onboard Transaction Log (Real-time QRIS payments)
                        OnboardTransactionList(
                            transactions = transactions,
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        )

                        // 3. Passenger Occupancy Bar
                        PassengerOccupancyBar(
                            currentPassengers = busInfo.currentPassengers,
                            capacity = busInfo.capacity,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

        // 3. BOTTOM-RIGHT SIMULATION CONTROLS (Floating)
        SimulationControlsBar(
            isExpanded = isSimulationExpanded,
            onToggleExpand = { isSimulationExpanded = !isSimulationExpanded },
            onSimulatePayment = {
                DisplaySyncRepository.triggerManualPayment()
            },
            onSimulateApproachingStop = {
                isApproachingAnnouncementActive = true
                simulatedDistanceMeters = 250.0
                nextStop?.let {
                    announcementManager.announceApproachingStop(it)
                }
            },
            onSimulateArrivedStop = {
                isApproachingAnnouncementActive = false
                simulatedDistanceMeters = 0.0
                nextStop?.let {
                    announcementManager.announceArrivedAtStop(it)
                }
            },
            onNextStop = {
                if (currentStopIndex < allStops.size - 1) {
                    currentStopIndex++
                    simulatedDistanceMeters = 850.0
                    isApproachingAnnouncementActive = false
                } else {
                    currentStopIndex = 0
                    simulatedDistanceMeters = 500.0
                }
            },
            onAdjustPassenger = { delta ->
                DisplaySyncRepository.updatePassengerCount(busInfo.currentPassengers + delta)
            },
            backendUrl = DisplaySyncRepository.baseUrl,
            onUpdateBackendUrl = { DisplaySyncRepository.baseUrl = it },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 6.dp, end = 6.dp)
        )

        // 4. OVERLAY: DRIVER SHIFT HANDOVER MODAL
        DriverShiftModal(
            isVisible = isDriverShiftModalVisible,
            bus = busInfo,
            onDismiss = { isDriverShiftModalVisible = false },
            onHandoverSuccess = { newDriver, newShift, newBus ->
                currentStopIndex = 0
                DisplaySyncRepository.handoverDriverShift(newDriver, newShift, newBus)
                announcementManager.announceDriverShift(newDriver.name, newShift)
            },
            onEndDuty = {
                DisplaySyncRepository.endDriverDuty()
            }
        )

        // 5. OVERLAY: PAYMENT SUCCESS POPUP (High Priority on Top)
        PaymentSuccessModal(
            event = activePaymentEvent,
            onDismiss = { activePaymentEvent = null }
        )
    }
}
}

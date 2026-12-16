package com.lalampah.display.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lalampah.display.data.api.DisplaySyncRepository
import com.lalampah.display.data.model.BusInfo
import com.lalampah.display.data.model.DriverProfile
import com.lalampah.display.data.model.DummyTransitData
import com.lalampah.display.ui.theme.*

private enum class ShiftInputTarget {
    NIP, PIN
}

@Composable
fun DriverShiftModal(
    isVisible: Boolean,
    bus: BusInfo,
    onDismiss: () -> Unit,
    onHandoverSuccess: (DriverProfile, String, BusInfo) -> Unit,
    onEndDuty: () -> Unit
) {
    if (!isVisible) return

    val registeredDrivers = DummyTransitData.registeredDrivers
    val availableShifts = DummyTransitData.availableShifts

    // Start empty so the on-duty driver logs in with their own credentials
    var enteredNip by remember { mutableStateOf("") }
    var enteredPin by remember { mutableStateOf("") }
    var activeTarget by remember { mutableStateOf(ShiftInputTarget.NIP) }

    var selectedShift by remember {
        mutableStateOf(
            if (bus.currentShift.contains("Pagi")) availableShifts[1] else availableShifts[0]
        )
    }
    var pinErrorMessage by remember { mutableStateOf<String?>(null) }

    // Helper: Find driver by entered NIP/username
    val matchedDriver: DriverProfile? = remember(enteredNip) {
        val clean = enteredNip.trim().lowercase()
        if (clean.isEmpty()) null
        else {
            registeredDrivers.find { d ->
                d.nip.lowercase() == clean ||
                d.nip.replace("drv-3273-", "").lowercase() == clean ||
                d.nip.replace("drv-tmb-", "").lowercase() == clean ||
                d.nip.replace("drv-", "").lowercase() == clean ||
                (clean.endsWith("001") && (d.id == 1L || d.id == 4L)) ||
                (clean.endsWith("002") && (d.id == 2L || d.id == 7L)) ||
                (clean.endsWith("003") && (d.id == 3L || d.id == 8L)) ||
                (clean.endsWith("004") && d.id == 9L) ||
                (clean.endsWith("005") && d.id == 10L) ||
                (clean.endsWith("006") && d.id == 11L) ||
                d.name.lowercase().contains(clean)
            }
        }
    }

    val effectiveDriver: DriverProfile = remember(enteredNip, matchedDriver, selectedShift) {
        matchedDriver ?: DriverProfile(
            id = enteredNip.filter { it.isDigit() }.toLongOrNull() ?: 4L,
            nip = enteredNip.trim().uppercase(),
            name = when {
                enteredNip.contains("001") -> "Hendra Gunawan"
                enteredNip.contains("002") -> "BUDI SANDRA"
                enteredNip.contains("003") -> "Dadang Suherman"
                enteredNip.contains("004") -> "Dadang Wahyudi"
                enteredNip.contains("005") -> "Agus Mulyana"
                enteredNip.contains("006") -> "Ujang Sutisna"
                else -> "Pengemudi (${enteredNip.trim().uppercase()})"
            },
            phone = "0812-3273-0000",
            pin = "1234",
            defaultShift = selectedShift,
            avatarInitials = enteredNip.takeLast(2).uppercase().ifEmpty { "DR" }
        )
    }

    val allBuses by DisplaySyncRepository.allBuses.collectAsState()
    var manualBusOverride by remember { mutableStateOf<BusInfo?>(null) }
    var isBusDropdownExpanded by remember { mutableStateOf(false) }

    val autoDetectedBus = remember(effectiveDriver, enteredNip, bus, allBuses) {
        if (enteredNip.isBlank()) bus
        else DisplaySyncRepository.getBusForDriver(effectiveDriver)
    }

    val selectedBus = manualBusOverride ?: autoDetectedBus
    var isDriverDropdownExpanded by remember { mutableStateOf(false) }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.55f))
            .clickable(onClick = onDismiss),
        contentAlignment = Alignment.Center
    ) {
        val screenWidth = maxWidth
        val screenHeight = maxHeight
        val isCompactHeight = screenHeight < 560.dp
        val isCompactWidth = screenWidth < 780.dp

        // Modal Card Container - fully responsive bounds
        Card(
            modifier = Modifier
                .widthIn(max = 840.dp)
                .fillMaxWidth(if (isCompactWidth) 0.96f else 0.90f)
                .heightIn(max = 600.dp)
                .fillMaxHeight(if (isCompactHeight) 0.96f else 0.90f)
                .clickable(enabled = false) {}, // prevent click-through dismissal
            shape = RoundedCornerShape(if (isCompactHeight) 14.dp else 20.dp),
            colors = CardDefaults.cardColors(containerColor = BackgroundPure),
            elevation = CardDefaults.cardElevation(defaultElevation = 16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(if (isCompactHeight) 12.dp else 18.dp),
                verticalArrangement = Arrangement.spacedBy(if (isCompactHeight) 8.dp else 12.dp)
            ) {
                // 1. MODAL HEADER
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(if (isCompactHeight) 34.dp else 40.dp)
                                .clip(CircleShape)
                                .background(LalampahBlueLight),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Badge,
                                contentDescription = null,
                                tint = LalampahBlue,
                                modifier = Modifier.size(if (isCompactHeight) 18.dp else 22.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Serah Terima Tugas Pengemudi (Shift Handover)",
                                fontSize = if (isCompactHeight) 14.sp else 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = "Armada ${bus.plateNumber} • ${bus.route.code} ${bus.route.name}",
                                fontSize = if (isCompactHeight) 10.sp else 11.sp,
                                color = TextSecondary
                            )
                        }
                    }

                    // Close Button
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(if (isCompactHeight) 32.dp else 36.dp)
                            .clip(CircleShape)
                            .background(SurfaceTint)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Tutup",
                            tint = TextSecondary,
                            modifier = Modifier.size(if (isCompactHeight) 16.dp else 18.dp)
                        )
                    }
                }

                Divider(color = BorderStroke, thickness = 1.dp)

                // 2. TWO-COLUMN CONTENT
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(if (isCompactHeight) 10.dp else 16.dp)
                ) {
                    // LEFT COLUMN: Current Duty Info & End Duty Action
                    Column(
                        modifier = Modifier
                            .weight(0.36f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(12.dp))
                            .background(SurfaceTint)
                            .border(1.dp, BorderStroke, RoundedCornerShape(12.dp))
                            .padding(if (isCompactHeight) 10.dp else 14.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(if (isCompactHeight) 10.dp else 14.dp)
                    ) {
                        // 1. Header: Status Armada
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DirectionsBus,
                                    contentDescription = null,
                                    tint = LalampahBlue,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "STATUS ARMADA",
                                    fontSize = if (isCompactHeight) 10.sp else 11.sp,
                                    fontWeight = FontWeight.Black,
                                    color = TextSecondary,
                                    letterSpacing = 0.5.sp
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (bus.status == "active") LalampahGreenLight else LalampahBlueLight)
                                    .padding(horizontal = 7.dp, vertical = 3.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (bus.status == "active") "● BEROPERASI" else "● STANDBY / DEPO",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (bus.status == "active") LalampahGreenDark else LalampahBlue
                                )
                            }
                        }

                        // 2. Current Driver Profile Card
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(BackgroundPure)
                                .border(1.dp, BorderStroke, RoundedCornerShape(10.dp))
                                .padding(if (isCompactHeight) 8.dp else 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(if (isCompactHeight) 38.dp else 44.dp)
                                    .clip(CircleShape)
                                    .background(LalampahBlueLight),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = null,
                                    tint = LalampahBlue,
                                    modifier = Modifier.size(if (isCompactHeight) 22.dp else 26.dp)
                                )
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "PENGEMUDI DINAS",
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextSecondary,
                                    letterSpacing = 0.5.sp
                                )
                                Text(
                                    text = bus.driverName,
                                    fontSize = if (isCompactHeight) 12.5.sp else 14.sp,
                                    fontWeight = FontWeight.Black,
                                    color = TextPrimary
                                )
                                Text(
                                    text = bus.currentShift,
                                    fontSize = if (isCompactHeight) 9.5.sp else 10.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = LalampahGreenDark
                                )
                            }
                        }

                        // 3. Info Operasional Detail (Unified Transit Card)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(BackgroundPure)
                                .border(1.dp, BorderStroke, RoundedCornerShape(10.dp))
                                .padding(if (isCompactHeight) 8.dp else 12.dp),
                            verticalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            InfoRowItem(label = "Operator", value = bus.operatorName)
                            HorizontalDivider(color = BorderStroke.copy(alpha = 0.5f), thickness = 0.8.dp)
                            InfoRowItem(label = "No. Polisi", value = bus.plateNumber)
                            HorizontalDivider(color = BorderStroke.copy(alpha = 0.5f), thickness = 0.8.dp)
                            InfoRowItem(label = "Trayek / Koridor", value = bus.route.code)
                            HorizontalDivider(color = BorderStroke.copy(alpha = 0.5f), thickness = 0.8.dp)
                            InfoRowItem(label = "Kapasitas Bus", value = "${bus.capacity} Kursi")
                            HorizontalDivider(color = BorderStroke.copy(alpha = 0.5f), thickness = 0.8.dp)
                            InfoRowItem(label = "Penumpang di Kabin", value = "${bus.currentPassengers} Orang")
                        }

                        Spacer(modifier = Modifier.weight(1f))

                        // 4. Tombol Selesai Operasional / Depo
                        OutlinedButton(
                            onClick = {
                                onEndDuty()
                                onDismiss()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(if (isCompactHeight) 36.dp else 40.dp),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = Color(0xFFFEF2F2),
                                contentColor = LalampahRed
                            ),
                            border = androidx.compose.foundation.BorderStroke(1.dp, LalampahRed.copy(alpha = 0.4f))
                        ) {
                            Icon(
                                imageVector = Icons.Default.PowerSettingsNew,
                                contentDescription = null,
                                tint = LalampahRed,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Akhiri Operasional (Depo)",
                                fontSize = if (isCompactHeight) 10.sp else 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = LalampahRed
                            )
                        }
                    }

                    // RIGHT COLUMN: Login with Username/NIP & PIN (Scrollable if screen is low-height)
                    Column(
                        modifier = Modifier
                            .weight(0.64f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(if (isCompactHeight) 8.dp else 10.dp)
                    ) {
                        Text(
                            text = "LOGIN DINAS PENGEMUDI PENGGANTI",
                            fontSize = if (isCompactHeight) 10.5.sp else 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextSecondary,
                            letterSpacing = 0.5.sp
                        )

                        // Dual Row: Input Fields (Left) + Keypad (Right)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(if (isCompactHeight) 10.dp else 14.dp)
                        ) {
                            // Left Side: NIP, PIN & Shift Fields
                            Column(
                                modifier = Modifier.weight(0.56f),
                                verticalArrangement = Arrangement.spacedBy(if (isCompactHeight) 6.dp else 8.dp)
                            ) {
                                // 1. Username / NIP Field
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "Username / NIP Pengemudi",
                                        fontSize = if (isCompactHeight) 9.5.sp else 10.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = TextPrimary
                                    )

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(
                                                if (activeTarget == ShiftInputTarget.NIP) LalampahBlueLight.copy(alpha = 0.4f) else BackgroundPure
                                            )
                                            .border(
                                                width = if (activeTarget == ShiftInputTarget.NIP) 1.5.dp else 1.dp,
                                                color = if (activeTarget == ShiftInputTarget.NIP) LalampahBlue else BorderStroke,
                                                shape = RoundedCornerShape(8.dp)
                                            )
                                            .clickable { activeTarget = ShiftInputTarget.NIP }
                                            .padding(horizontal = 8.dp, vertical = if (isCompactHeight) 5.dp else 7.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Badge,
                                            contentDescription = null,
                                            tint = if (activeTarget == ShiftInputTarget.NIP) LalampahBlue else TextSecondary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        BasicTextField(
                                            value = enteredNip,
                                            onValueChange = {
                                                enteredNip = it
                                                manualBusOverride = null
                                                pinErrorMessage = null
                                                activeTarget = ShiftInputTarget.NIP
                                            },
                                            textStyle = TextStyle(
                                                fontSize = if (isCompactHeight) 11.5.sp else 12.sp,
                                                fontWeight = if (enteredNip.isNotEmpty()) FontWeight.Bold else FontWeight.Normal,
                                                color = if (enteredNip.isNotEmpty()) TextPrimary else TextMuted
                                            ),
                                            cursorBrush = SolidColor(LalampahBlue),
                                            singleLine = true,
                                            keyboardOptions = KeyboardOptions(
                                                keyboardType = KeyboardType.Text,
                                                imeAction = ImeAction.Next
                                            ),
                                            keyboardActions = KeyboardActions(
                                                onNext = { activeTarget = ShiftInputTarget.PIN }
                                            ),
                                            modifier = Modifier
                                                .weight(1f)
                                                .clickable { activeTarget = ShiftInputTarget.NIP },
                                            decorationBox = { innerTextField ->
                                                if (enteredNip.isEmpty()) {
                                                    Text(
                                                        text = "Ketik atau pilih NIP...",
                                                        fontSize = if (isCompactHeight) 11.sp else 12.sp,
                                                        color = TextMuted
                                                    )
                                                }
                                                innerTextField()
                                            }
                                        )

                                        // Dedicated Clear Button (✕) to delete NIP
                                        if (enteredNip.isNotEmpty()) {
                                            Box(
                                                modifier = Modifier
                                                    .size(22.dp)
                                                    .clip(CircleShape)
                                                    .background(SurfaceTint)
                                                    .clickable {
                                                        enteredNip = ""
                                                        enteredPin = ""
                                                        manualBusOverride = null
                                                        activeTarget = ShiftInputTarget.NIP
                                                        pinErrorMessage = null
                                                    },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Close,
                                                    contentDescription = "Hapus NIP",
                                                    tint = LalampahRed,
                                                    modifier = Modifier.size(13.dp)
                                                )
                                            }
                                        }

                                        // Dropdown Selector Button for Registered Drivers
                                        Box {
                                            IconButton(
                                                onClick = { isDriverDropdownExpanded = !isDriverDropdownExpanded },
                                                modifier = Modifier.size(24.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.ArrowDropDown,
                                                    contentDescription = "Pilih Pengemudi",
                                                    tint = LalampahBlue,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }

                                            DropdownMenu(
                                                expanded = isDriverDropdownExpanded,
                                                onDismissRequest = { isDriverDropdownExpanded = false }
                                            ) {
                                                registeredDrivers.forEach { driver ->
                                                    DropdownMenuItem(
                                                        text = {
                                                            Column(modifier = Modifier.padding(vertical = 2.dp)) {
                                                                Text(
                                                                    text = driver.name,
                                                                    fontWeight = FontWeight.Bold,
                                                                    fontSize = 12.sp,
                                                                    color = TextPrimary
                                                                )
                                                                Text(
                                                                    text = "${driver.nip} • ${driver.defaultShift}",
                                                                    fontSize = 10.sp,
                                                                    color = TextSecondary
                                                                )
                                                            }
                                                        },
                                                        onClick = {
                                                            enteredNip = driver.nip
                                                            enteredPin = driver.pin
                                                            manualBusOverride = null
                                                            selectedShift = driver.defaultShift
                                                            activeTarget = ShiftInputTarget.PIN
                                                            pinErrorMessage = null
                                                            isDriverDropdownExpanded = false
                                                        }
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    // Driver identity verification pill
                                    if (enteredNip.isNotBlank()) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(LalampahGreenLight)
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.CheckCircle,
                                                contentDescription = null,
                                                tint = LalampahGreenDark,
                                                modifier = Modifier.size(11.dp)
                                            )
                                            Text(
                                                text = "${effectiveDriver.name} (${effectiveDriver.nip})",
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = LalampahGreenDark
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(2.dp))

                                        // Armada Bus Terdeteksi Sesuai Akun Pengemudi
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(Color(0xFFFEF3C7))
                                                .border(1.dp, Color(0xFFFCD34D), RoundedCornerShape(6.dp))
                                                .padding(horizontal = 7.dp, vertical = 4.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.DirectionsBus,
                                                    contentDescription = null,
                                                    tint = Color(0xFFD97706),
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Column {
                                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                        Text(
                                                            text = "ARMADA:",
                                                            fontSize = 8.5.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = Color(0xFF92400E)
                                                        )
                                                        Text(
                                                            text = selectedBus.plateNumber,
                                                            fontSize = 11.sp,
                                                            fontWeight = FontWeight.ExtraBold,
                                                            color = Color(0xFFB45309)
                                                        )
                                                        Text(
                                                            text = "(${selectedBus.route.code})",
                                                            fontSize = 9.5.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = Color(0xFF92400E)
                                                        )
                                                    }
                                                    Text(
                                                        text = "${selectedBus.route.origin} ⇄ ${selectedBus.route.destination}",
                                                        fontSize = 9.sp,
                                                        color = Color(0xFF78350F),
                                                        fontWeight = FontWeight.Medium
                                                    )
                                                }
                                            }

                                            // Dropdown Ganti Armada Jika Mengendarai Bus Pengganti
                                            Box {
                                                Text(
                                                    text = "Ubah",
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFFB45309),
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(4.dp))
                                                        .background(Color(0xFFFDE68A))
                                                        .clickable { isBusDropdownExpanded = !isBusDropdownExpanded }
                                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                                )

                                                DropdownMenu(
                                                    expanded = isBusDropdownExpanded,
                                                    onDismissRequest = { isBusDropdownExpanded = false }
                                                ) {
                                                    allBuses.forEach { b ->
                                                        DropdownMenuItem(
                                                            text = {
                                                                Column {
                                                                    Text(
                                                                        text = "${b.plateNumber} (${b.route.code})",
                                                                        fontWeight = FontWeight.Bold,
                                                                        fontSize = 11.sp,
                                                                        color = TextPrimary
                                                                    )
                                                                    Text(
                                                                        text = "${b.route.origin} - ${b.route.destination}",
                                                                        fontSize = 9.5.sp,
                                                                        color = TextSecondary
                                                                    )
                                                                }
                                                            },
                                                            onClick = {
                                                                manualBusOverride = b
                                                                isBusDropdownExpanded = false
                                                            }
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                // 2. PIN Pengemudi (4-Digit)
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "PIN Pengemudi (4-Digit)",
                                        fontSize = if (isCompactHeight) 9.5.sp else 10.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = TextPrimary
                                    )

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(
                                                if (activeTarget == ShiftInputTarget.PIN) LalampahBlueLight.copy(alpha = 0.4f) else BackgroundPure
                                            )
                                            .border(
                                                width = if (activeTarget == ShiftInputTarget.PIN) 1.5.dp else 1.dp,
                                                color = if (activeTarget == ShiftInputTarget.PIN) LalampahBlue else BorderStroke,
                                                shape = RoundedCornerShape(8.dp)
                                            )
                                            .clickable { activeTarget = ShiftInputTarget.PIN }
                                            .padding(horizontal = 8.dp, vertical = if (isCompactHeight) 5.dp else 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            repeat(4) { index ->
                                                val isFilled = index < enteredPin.length
                                                Box(
                                                    modifier = Modifier
                                                        .size(if (isCompactHeight) 11.dp else 13.dp)
                                                        .clip(CircleShape)
                                                        .background(
                                                            if (isFilled) LalampahBlue else SurfaceTint
                                                        )
                                                        .border(
                                                            1.dp,
                                                            if (isFilled) LalampahBlue else BorderStroke,
                                                            CircleShape
                                                        )
                                                )
                                            }
                                        }

                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            // Clear PIN Button (✕)
                                            if (enteredPin.isNotEmpty()) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(18.dp)
                                                        .clip(CircleShape)
                                                        .background(SurfaceTint)
                                                        .clickable {
                                                            enteredPin = ""
                                                            pinErrorMessage = null
                                                            activeTarget = ShiftInputTarget.PIN
                                                        },
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Close,
                                                        contentDescription = "Hapus PIN",
                                                        tint = LalampahRed,
                                                        modifier = Modifier.size(11.dp)
                                                    )
                                                }
                                            }

                                            // Quick Auto PIN Demo Chip
                                            if (matchedDriver != null) {
                                                Text(
                                                    text = "PIN: ${matchedDriver.pin}",
                                                    fontSize = 8.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = LalampahBlue,
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(4.dp))
                                                        .background(LalampahBlueLight)
                                                        .clickable {
                                                            enteredPin = matchedDriver.pin
                                                            pinErrorMessage = null
                                                        }
                                                        .padding(horizontal = 4.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }

                                    if (pinErrorMessage != null) {
                                        Text(
                                            text = pinErrorMessage!!,
                                            fontSize = 9.sp,
                                            color = LalampahRed,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                // 3. Shift Selection Chips
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "Jadwal Shift Dinas",
                                        fontSize = if (isCompactHeight) 9.5.sp else 10.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = TextPrimary
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        availableShifts.forEach { shift ->
                                            val isSelected = selectedShift == shift
                                            val shortLabel = when {
                                                shift.contains("Pagi") -> "Pagi"
                                                shift.contains("Siang") -> "Siang"
                                                else -> "Malam"
                                            }

                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(
                                                        if (isSelected) LalampahGreenLight else SurfaceTint
                                                    )
                                                    .border(
                                                        1.dp,
                                                        if (isSelected) LalampahGreen else BorderStroke,
                                                        RoundedCornerShape(6.dp)
                                                    )
                                                    .clickable { selectedShift = shift }
                                                    .padding(vertical = if (isCompactHeight) 3.dp else 5.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = shortLabel,
                                                    fontSize = if (isCompactHeight) 9.sp else 10.sp,
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                    color = if (isSelected) LalampahGreenDark else TextSecondary
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // Right Side: Numeric Keypad
                            Column(
                                modifier = Modifier.weight(0.44f),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                // Active Input Target Indicator
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (activeTarget == ShiftInputTarget.NIP) "Input: NIP" else "Input: PIN",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = LalampahBlue
                                    )
                                    Text(
                                        text = "C=Hapus",
                                        fontSize = 8.sp,
                                        color = TextSecondary
                                    )
                                }
                                val keys = listOf(
                                    listOf("1", "2", "3"),
                                    listOf("4", "5", "6"),
                                    listOf("7", "8", "9"),
                                    listOf("C", "0", "⌫")
                                )

                                val keyBtnHeight = if (isCompactHeight) 32.dp else 38.dp

                                keys.forEach { rowKeys ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(keyBtnHeight),
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        rowKeys.forEach { key ->
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .fillMaxHeight()
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(
                                                        when (key) {
                                                            "C" -> Color(0xFFFEE2E2)
                                                            "⌫" -> SurfaceTint
                                                            else -> BackgroundPure
                                                        }
                                                    )
                                                    .border(1.dp, BorderStroke, RoundedCornerShape(6.dp))
                                                    .clickable {
                                                        when (key) {
                                                            "C" -> {
                                                                if (activeTarget == ShiftInputTarget.PIN) {
                                                                    enteredPin = ""
                                                                } else {
                                                                    enteredNip = ""
                                                                }
                                                                pinErrorMessage = null
                                                            }
                                                            "⌫" -> {
                                                                if (activeTarget == ShiftInputTarget.PIN) {
                                                                    if (enteredPin.isNotEmpty()) {
                                                                        enteredPin = enteredPin.dropLast(1)
                                                                        pinErrorMessage = null
                                                                    }
                                                                } else {
                                                                    if (enteredNip.isNotEmpty()) {
                                                                        enteredNip = enteredNip.dropLast(1)
                                                                        pinErrorMessage = null
                                                                    }
                                                                }
                                                            }
                                                            else -> {
                                                                if (activeTarget == ShiftInputTarget.PIN) {
                                                                    if (enteredPin.length < 4) {
                                                                        enteredPin += key
                                                                        pinErrorMessage = null
                                                                    }
                                                                } else {
                                                                    enteredNip += key
                                                                    pinErrorMessage = null
                                                                }
                                                            }
                                                        }
                                                    },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = key,
                                                    fontSize = if (isCompactHeight) 12.sp else 14.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = when (key) {
                                                        "C" -> LalampahRed
                                                        else -> TextPrimary
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Full-width prominent "Mulai Dinas (Konfirmasi)" action button
                        Button(
                            onClick = {
                                val validPin = matchedDriver?.pin ?: "1234"
                                if (enteredPin == validPin || enteredPin == "1234") {
                                    pinErrorMessage = null
                                    onHandoverSuccess(effectiveDriver, selectedShift, selectedBus)
                                    onDismiss()
                                } else {
                                    pinErrorMessage = "PIN Salah! Gunakan PIN: $validPin atau 1234"
                                    enteredPin = ""
                                }
                            },
                            enabled = enteredNip.isNotBlank() && enteredPin.length == 4,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(if (isCompactHeight) 38.dp else 42.dp),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = LalampahGreen,
                                disabledContainerColor = SurfaceTint
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Mulai Dinas (Konfirmasi)",
                                fontSize = if (isCompactHeight) 11.sp else 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InfoRowItem(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, fontSize = 10.5.sp, color = TextSecondary)
        Text(text = value, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
    }
}

package com.lalampah.display.ui.components

import android.graphics.Bitmap
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lalampah.display.R
import com.lalampah.display.data.api.DisplaySyncRepository
import com.lalampah.display.data.model.BusInfo
import com.lalampah.display.ui.theme.*
import com.lalampah.display.utils.QrCodeGenerator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun QrisSection(
    bus: BusInfo,
    modifier: Modifier = Modifier
) {
    var isQrisActive by remember(bus.status) {
        mutableStateOf(bus.status == "active")
    }

    var qrBitmap by remember(bus.paymentQrPayload) {
        mutableStateOf<Bitmap?>(null)
    }

    LaunchedEffect(bus.paymentQrPayload) {
        withContext(Dispatchers.Default) {
            qrBitmap = QrCodeGenerator.generateQrBitmap(
                content = bus.paymentQrPayload,
                width = 768,
                height = 768
            )
        }
    }

    // Gentle pulsing border when active
    val infiniteTransition = rememberInfiniteTransition(label = "qrPulse")
    val pulseBorderAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    BoxWithConstraints(
        modifier = modifier
            .shadow(2.dp, RoundedCornerShape(16.dp), clip = false)
            .clip(RoundedCornerShape(16.dp))
            .background(BackgroundPure)
            .border(
                1.5.dp,
                if (isQrisActive) LalampahGreen.copy(alpha = pulseBorderAlpha) else BorderStroke,
                RoundedCornerShape(16.dp)
            )
    ) {
        val availableHeight = maxHeight
        val availableWidth = maxWidth
        val isCompact = availableHeight < 480.dp || availableWidth < 280.dp
        val isSuperCompact = availableHeight < 360.dp

        // Dynamic QR code size based on viewport constraints
        val calculatedQrSize = ((availableHeight - (if (isCompact) 115.dp else 150.dp)) * 0.90f)
            .coerceIn(110.dp, 280.dp)
            .coerceAtMost(availableWidth - (if (isCompact) 24.dp else 40.dp))

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(if (isCompact) 10.dp else 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // 1. Title with Official Lalampah Emblem + Indikator Status (Aktif / Non-Aktif)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(if (isCompact) 6.dp else 8.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.logo_lalampah),
                        contentDescription = "Emblem Lalampah",
                        modifier = Modifier.size(if (isCompact) 18.dp else 22.dp)
                    )
                    Text(
                        text = "QRIS ONBOARD",
                        color = TextPrimary,
                        fontSize = if (isCompact) 11.sp else 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                }

                // Interactive Status Indicator Badge (Tap to toggle)
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (isQrisActive) LalampahGreenLight else Color(0xFFF1F5F9),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (isQrisActive) LalampahGreen else Color(0xFFCBD5E1)
                    ),
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { isQrisActive = !isQrisActive }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(if (isQrisActive) LalampahGreenDark else Color(0xFF94A3B8))
                        )
                        Text(
                            text = if (isQrisActive) "AKTIF" else "NON-AKTIF",
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isQrisActive) LalampahGreenDark else Color(0xFF64748B)
                        )
                    }
                }
            }

            // 2. QR Code Container (Visible when Active, Placeholder when Inactive)
            Box(
                modifier = Modifier
                    .size(calculatedQrSize)
                    .clip(RoundedCornerShape(if (isCompact) 12.dp else 16.dp))
                    .background(if (isQrisActive) BackgroundPure else Color(0xFFF8FAFC))
                    .border(
                        1.5.dp,
                        if (isQrisActive) BorderStroke else Color(0xFFE2E8F0),
                        RoundedCornerShape(if (isCompact) 12.dp else 16.dp)
                    )
                    .padding(if (isCompact) 5.dp else 8.dp),
                contentAlignment = Alignment.Center
            ) {
                if (isQrisActive) {
                    if (qrBitmap != null) {
                        Image(
                            bitmap = qrBitmap!!.asImageBitmap(),
                            contentDescription = "QRIS Lalampah Bus",
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Text(
                            text = "Menyiapkan QR...",
                            color = TextSecondary,
                            fontSize = if (isCompact) 10.sp else 12.sp
                        )
                    }
                } else {
                    // NON-AKTIF STATE: QR TIDAK MUNCUL
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(if (isCompact) 6.dp else 8.dp),
                        modifier = Modifier.padding(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(if (isCompact) 44.dp else 56.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFF1F5F9)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Block,
                                contentDescription = "QR Nonaktif",
                                tint = Color(0xFF94A3B8),
                                modifier = Modifier.size(if (isCompact) 24.dp else 30.dp)
                            )
                        }
                        Text(
                            text = "QRIS NON-AKTIF",
                            color = Color(0xFF475569),
                            fontSize = if (isCompact) 11.sp else 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Pembayaran ditutup sementara",
                            color = TextSecondary,
                            fontSize = if (isCompact) 8.5.sp else 10.sp,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = LalampahBlueLight,
                            modifier = Modifier.clickable { isQrisActive = true }
                        ) {
                            Text(
                                text = "Ketuk untuk Aktifkan",
                                color = LalampahBlue,
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }

            // 3. Instructional Text
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(if (isCompact) 2.dp else 4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (!isSuperCompact) {
                    Text(
                        text = if (isQrisActive) "Pindai dengan Kamera HP / App" else "Layanan Tiket QRIS Sedang Ditutup",
                        color = if (isQrisActive) TextPrimary else TextSecondary,
                        fontSize = if (isCompact) 9.5.sp else 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isQrisActive) "Mendukung QRIS Bank & E-Wallet" else "Gunakan metode tiket fisik atau transit",
                        color = TextSecondary,
                        fontSize = if (isCompact) 8.5.sp else 9.5.sp
                    )
                }
            }

            // 4. Fare Badge
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(if (isCompact) 8.dp else 10.dp))
                    .background(
                        if (isQrisActive) {
                            Brush.horizontalGradient(
                                colors = listOf(LalampahGreenLight, LalampahBlueLight)
                            )
                        } else {
                            Brush.horizontalGradient(
                                colors = listOf(Color(0xFFF1F5F9), Color(0xFFE2E8F0))
                            )
                        }
                    )
                    .border(
                        1.dp,
                        if (isQrisActive) Color(0xFFA7F3D0) else Color(0xFFCBD5E1),
                        RoundedCornerShape(if (isCompact) 8.dp else 10.dp)
                    )
                    .padding(vertical = if (isCompact) 5.dp else 8.dp, horizontal = if (isCompact) 8.dp else 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = if (isQrisActive) "TARIF PERJALANAN" else "STATUS OPERASIONAL",
                            color = TextSecondary,
                            fontSize = if (isCompact) 8.sp else 9.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = if (isQrisActive) "Rp 5.000 (Flat)" else "STANDBY / TUTUP",
                            color = if (isQrisActive) LalampahGreenDark else Color(0xFF64748B),
                            fontSize = if (isCompact) 12.sp else 14.sp,
                            fontWeight = FontWeight.Black
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (isQrisActive) LalampahBlue else Color(0xFF94A3B8))
                            .padding(horizontal = if (isCompact) 5.dp else 7.dp, vertical = if (isCompact) 2.dp else 3.dp)
                    ) {
                        Icon(
                            imageVector = if (isQrisActive) Icons.Default.Verified else Icons.Default.Block,
                            contentDescription = null,
                            tint = PureWhite,
                            modifier = Modifier.size(if (isCompact) 10.dp else 12.dp)
                        )
                        Text(
                            text = if (isQrisActive) "Transit 2 Jam Rp 0" else "Non-Aktif",
                            color = PureWhite,
                            fontSize = if (isCompact) 8.5.sp else 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

package com.lalampah.display.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lalampah.display.R
import com.lalampah.display.data.model.PaymentNotificationEvent
import com.lalampah.display.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun PaymentSuccessModal(
    event: PaymentNotificationEvent?,
    onDismiss: () -> Unit
) {
    if (event == null) return

    LaunchedEffect(event) {
        delay(3000) // Display overlay for 3 seconds then auto-dismiss
        onDismiss()
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.55f)),
        contentAlignment = Alignment.Center
    ) {
        val isCompactHeight = maxHeight < 460.dp

        // Modal Card - Responsive width and height with internal scrolling support
        Column(
            modifier = Modifier
                .widthIn(max = 440.dp)
                .fillMaxWidth(0.90f)
                .heightIn(max = 480.dp)
                .clip(RoundedCornerShape(if (isCompactHeight) 14.dp else 20.dp))
                .background(BackgroundPure)
                .border(2.dp, LalampahGreen, RoundedCornerShape(if (isCompactHeight) 14.dp else 20.dp))
                .verticalScroll(rememberScrollState())
                .padding(if (isCompactHeight) 14.dp else 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(if (isCompactHeight) 10.dp else 14.dp)
        ) {
            // Success Icon
            Box(
                modifier = Modifier
                    .size(if (isCompactHeight) 48.dp else 68.dp)
                    .clip(CircleShape)
                    .background(LalampahGreenLight)
                    .border(2.dp, LalampahGreen, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = LalampahGreen,
                    modifier = Modifier.size(if (isCompactHeight) 32.dp else 44.dp)
                )
            }

            // Headings
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "PEMBAYARAN BERHASIL!",
                    color = TextPrimary,
                    fontSize = if (isCompactHeight) 16.sp else 19.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.5.sp
                )
                Text(
                    text = "Tiket Perjalanan Lalampah Terverifikasi",
                    color = TextSecondary,
                    fontSize = if (isCompactHeight) 10.5.sp else 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            // Details Breakdown Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(SurfaceTint)
                    .border(1.dp, BorderStroke, RoundedCornerShape(10.dp))
                    .padding(if (isCompactHeight) 10.dp else 14.dp),
                verticalArrangement = Arrangement.spacedBy(if (isCompactHeight) 6.dp else 10.dp)
            ) {
                // Passenger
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
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = LalampahBlue,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Penumpang",
                            color = TextSecondary,
                            fontSize = 12.sp
                        )
                    }
                    Text(
                        text = event.passengerName,
                        color = TextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Fare
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Tarif Terbayar",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                    Text(
                        text = "Rp %,d".format(event.fare),
                        color = LalampahGreenDark,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black
                    )
                }

                // Ticket Code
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
                            imageVector = Icons.Default.ConfirmationNumber,
                            contentDescription = null,
                            tint = LalampahYellow,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Kode Tiket",
                            color = TextSecondary,
                            fontSize = 12.sp
                        )
                    }
                    Text(
                        text = event.ticketCode,
                        color = TextPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Text(
                text = "Pintu terbuka otomatis. Silakan masuk dengan tertib.",
                color = TextSecondary,
                fontSize = 11.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

package com.lalampah.display.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.FmdGood
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lalampah.display.data.model.HalteStop
import com.lalampah.display.data.model.HalteZone
import com.lalampah.display.ui.theme.*

@Composable
fun NextStopIndicator(
    currentStop: HalteStop?,
    nextStop: HalteStop?,
    subsequentStops: List<HalteStop>,
    distanceMeters: Double,
    estimatedMinutes: Int,
    isApproachingAnnouncementActive: Boolean,
    onHalteClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    // Blinking dot animation for live upcoming halte
    val infiniteTransition = rememberInfiniteTransition(label = "haltePulse")
    val dotAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dotAlpha"
    )

    BoxWithConstraints(modifier = modifier) {
        val isCompactHeight = maxHeight < 500.dp
        val isNarrowWidth = maxWidth < 600.dp

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(2.dp, RoundedCornerShape(14.dp), clip = false)
                .clip(RoundedCornerShape(14.dp))
                .background(BackgroundPure)
                .border(1.dp, BorderStroke, RoundedCornerShape(14.dp))
                .padding(if (isCompactHeight) 10.dp else 14.dp),
            verticalArrangement = Arrangement.spacedBy(if (isCompactHeight) 8.dp else 12.dp)
        ) {
        // 1. Header Label & Audio Announcement Indicator
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(LalampahGreen.copy(alpha = dotAlpha))
                )
                Text(
                    text = "PEMBERHENTIAN SELANJUTNYA (NEXT STOP)",
                    color = LalampahGreenDark,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (isApproachingAnnouncementActive) LalampahBlueLight else SurfaceTint)
                    .border(1.dp, if (isApproachingAnnouncementActive) LalampahBlue else BorderStroke, RoundedCornerShape(6.dp))
                    .clickable { onHalteClick() }
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.VolumeUp,
                    contentDescription = "Putar Suara Pengumuman",
                    tint = if (isApproachingAnnouncementActive) LalampahBlue else TextSecondary,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = if (isApproachingAnnouncementActive) "PENGUMUMAN AKTIF" else "TES SUARA",
                    color = if (isApproachingAnnouncementActive) LalampahBlue else TextSecondary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // 2. Prominent Halte Name Card (Clean Light Green Gradient)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            LalampahGreenLight,
                            SurfaceTint
                        )
                    )
                )
                .border(1.5.dp, LalampahGreen.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
                .clickable { onHalteClick() }
                .padding(horizontal = if (isCompactHeight) 10.dp else 14.dp, vertical = if (isCompactHeight) 8.dp else 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(if (isCompactHeight) 8.dp else 12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(if (isCompactHeight) 36.dp else 44.dp)
                        .clip(CircleShape)
                        .background(LalampahGreen),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.FmdGood,
                        contentDescription = null,
                        tint = PureWhite,
                        modifier = Modifier.size(if (isCompactHeight) 20.dp else 24.dp)
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text(
                        text = nextStop?.name ?: "Menuju Terminal Tujuan",
                        color = TextPrimary,
                        fontSize = if (isCompactHeight) 16.sp else 19.sp,
                        fontWeight = FontWeight.Black,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Silakan bersiap sebelum pintu terbuka",
                        color = TextSecondary,
                        fontSize = if (isCompactHeight) 9.5.sp else 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // Distance & ETA Badge
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                val distanceText = if (distanceMeters < 1000) {
                    "${distanceMeters.toInt()} Meter"
                } else {
                    String.format("%.1f Km", distanceMeters / 1000.0)
                }

                Text(
                    text = distanceText,
                    color = LalampahAmber600,
                    fontSize = if (isCompactHeight) 15.sp else 18.sp,
                    fontWeight = FontWeight.Black
                )
                Text(
                    text = "± $estimatedMinutes Menit Tiba",
                    color = TextPrimary,
                    fontSize = if (isCompactHeight) 9.5.sp else 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        // 3. Horizontal Route Timeline Sequence (Shown on regular displays >= 500dp)
        if (!isCompactHeight) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(SurfaceTint)
                    .border(1.dp, BorderStroke, RoundedCornerShape(8.dp))
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "HALTE BERIKUTNYA:",
                    color = TextSecondary,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Bold
                )

                if (subsequentStops.isNotEmpty()) {
                    subsequentStops.take(4).forEachIndexed { index, stop ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(BackgroundPure)
                                    .border(1.dp, BorderStroke, RoundedCornerShape(5.dp))
                                    .padding(horizontal = 6.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = stop.name,
                                    color = TextPrimary,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1
                                )
                            }

                            if (index < subsequentStops.take(4).size - 1) {
                                Icon(
                                    imageVector = Icons.Default.ArrowForward,
                                    contentDescription = null,
                                    tint = TextMuted,
                                    modifier = Modifier.size(11.dp)
                                )
                            }
                        }
                    }
                } else {
                    Text(
                        text = "Mendekati pemberhentian akhir trayek",
                        color = TextSecondary,
                        fontSize = 10.sp
                    )
                }
            }
        }
    }
}
}

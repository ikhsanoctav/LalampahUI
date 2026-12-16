package com.lalampah.display.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lalampah.display.R
import com.lalampah.display.data.model.BusInfo
import com.lalampah.display.ui.theme.*
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DriverHeaderBar(
    bus: BusInfo,
    onDriverClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var currentTimeString by remember {
        mutableStateOf(SimpleDateFormat("HH:mm:ss", Locale("id", "ID")).format(Date()))
    }

    LaunchedEffect(Unit) {
        while (true) {
            currentTimeString = SimpleDateFormat("HH:mm:ss", Locale("id", "ID")).format(Date())
            delay(1000)
        }
    }

    // Blinking live GPS pulse
    val infiniteTransition = rememberInfiniteTransition(label = "gpsPulse")
    val gpsAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "gpsAlpha"
    )

    BoxWithConstraints(modifier = modifier) {
        val availableWidth = maxWidth
        val isCompact = availableWidth < 880.dp
        val isNarrow = availableWidth < 700.dp

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(2.dp, RoundedCornerShape(14.dp), clip = false)
                .clip(RoundedCornerShape(14.dp))
                .background(BackgroundPure)
                .border(1.dp, BorderStroke, RoundedCornerShape(14.dp))
                .padding(horizontal = if (isCompact) 10.dp else 16.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 1. LEFT: Lalampah Official Branding & Corridor Name
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(if (isCompact) 8.dp else 12.dp)
            ) {
                // Official Horizontal Lalampah Logo
                Image(
                    painter = painterResource(id = R.drawable.logo_lalampah_horizontal),
                    contentDescription = "Logo Lalampah Bandung",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .height(if (isCompact) 26.dp else 32.dp)
                        .width(if (isNarrow) 90.dp else if (isCompact) 110.dp else 130.dp)
                )

                // Clean Divider
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(20.dp)
                        .background(BorderStroke)
                )

                // Corridor Badge & Name
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .height(40.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(SurfaceTint)
                        .border(1.dp, BorderStroke, RoundedCornerShape(8.dp))
                        .padding(horizontal = if (isCompact) 8.dp else 10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(5.dp))
                            .background(LalampahBlue)
                            .padding(horizontal = 6.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = bus.route.code,
                            color = PureWhite,
                            fontWeight = FontWeight.Bold,
                            fontSize = if (isCompact) 10.sp else 11.sp
                        )
                    }
                    if (!isNarrow) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = bus.route.name,
                            color = TextPrimary,
                            fontSize = if (isCompact) 10.5.sp else 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.widthIn(max = if (isCompact) 130.dp else 220.dp)
                        )
                    }
                }
            }

            // 2. RIGHT: Unified Operational Badges (Armada, Driver, GPS, Clock)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(if (isCompact) 6.dp else 8.dp)
            ) {
                // 2A. Armada Plate
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .height(40.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(SurfaceTint)
                        .border(1.dp, BorderStroke, RoundedCornerShape(8.dp))
                        .padding(horizontal = if (isCompact) 8.dp else 10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.DirectionsBus,
                        contentDescription = null,
                        tint = TextSecondary,
                        modifier = Modifier.size(15.dp)
                    )
                    if (!isCompact) {
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "ARMADA",
                            color = TextSecondary,
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = bus.plateNumber,
                        color = LalampahAmber600,
                        fontSize = if (isCompact) 11.5.sp else 12.5.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                // 2B. Driver Shift Card (Clickable to Handover) - Polished & Aligned
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .height(40.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(SurfaceTint)
                        .border(1.dp, BorderStroke, RoundedCornerShape(8.dp))
                        .clickable(onClick = onDriverClick)
                        .padding(horizontal = if (isCompact) 8.dp else 10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(LalampahGreenLight),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = LalampahGreenDark,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(
                        verticalArrangement = Arrangement.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "PENGEMUDI",
                                color = TextSecondary,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp
                            )
                            Box(
                                modifier = Modifier
                                    .size(3.dp)
                                    .clip(CircleShape)
                                    .background(LalampahGreen)
                            )
                            Text(
                                text = if (bus.currentShift.contains("Pagi")) "Shift 1" else if (bus.currentShift.contains("Siang")) "Shift 2" else "Shift 3",
                                color = LalampahGreenDark,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = bus.driverName,
                            color = TextPrimary,
                            fontSize = if (isCompact) 11.sp else 12.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.widthIn(max = if (isNarrow) 85.dp else if (isCompact) 110.dp else 160.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(LalampahBlueLight)
                            .border(0.8.dp, Color(0xFFBAE6FD), RoundedCornerShape(6.dp))
                            .padding(horizontal = 7.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.SwapHoriz,
                            contentDescription = "Ganti Shift",
                            tint = LalampahBlue,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "Ganti",
                            color = LalampahBlue,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // 2C. Live GPS indicator
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .height(40.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(LalampahGreenLight)
                        .border(1.dp, LalampahGreen.copy(alpha = 0.25f), RoundedCornerShape(8.dp))
                        .padding(horizontal = if (isCompact) 8.dp else 10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.GpsFixed,
                        contentDescription = null,
                        tint = LalampahGreenDark.copy(alpha = gpsAlpha),
                        modifier = Modifier.size(14.dp)
                    )
                    if (!isNarrow) {
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = if (isCompact) "GPS" else "GPS AKTIF",
                            color = LalampahGreenDark,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // 2D. Digital Clock
                Box(
                    modifier = Modifier
                        .height(40.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(TextPrimary)
                        .padding(horizontal = if (isCompact) 6.dp else 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = currentTimeString,
                            color = PureWhite,
                            fontSize = if (isCompact) 10.sp else 12.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false
                        )
                        Text(
                            text = "WIB",
                            color = PureWhite.copy(alpha = 0.7f),
                            fontSize = 7.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }
    }
}

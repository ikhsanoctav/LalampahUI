package com.lalampah.display.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lalampah.display.data.model.OnboardTransaction
import com.lalampah.display.ui.theme.*
import java.text.NumberFormat
import java.util.Locale

@Composable
fun OnboardTransactionList(
    transactions: List<OnboardTransaction>,
    modifier: Modifier = Modifier
) {
    val totalRevenue = transactions.sumOf { it.fare }
    val formattedRevenue = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
        .format(totalRevenue)
        .replace(",00", "")

    // Pulsing live indicator
    val infiniteTransition = rememberInfiniteTransition(label = "txPulse")
    val liveAlpha by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "liveAlpha"
    )

    BoxWithConstraints(modifier = modifier) {
        val isCompactHeight = maxHeight < 320.dp
        val isNarrowWidth = maxWidth < 600.dp

        Card(
            modifier = Modifier
                .fillMaxSize()
                .shadow(2.dp, RoundedCornerShape(14.dp), clip = false)
                .clip(RoundedCornerShape(14.dp))
                .background(BackgroundPure)
                .border(1.dp, BorderStroke, RoundedCornerShape(14.dp)),
            colors = CardDefaults.cardColors(containerColor = BackgroundPure),
            shape = RoundedCornerShape(14.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = if (isCompactHeight) 10.dp else 14.dp, vertical = if (isCompactHeight) 6.dp else 10.dp)
            ) {
                // 1. HEADER SECTION: Title & Live Revenue Metrics
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(if (isCompactHeight) 6.dp else 10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(if (isCompactHeight) 24.dp else 32.dp)
                                .clip(CircleShape)
                                .background(LalampahBlueLight),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.ReceiptLong,
                                contentDescription = null,
                                tint = LalampahBlue,
                                modifier = Modifier.size(if (isCompactHeight) 14.dp else 18.dp)
                            )
                        }

                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Text(
                                    text = "LOG TRANSAKSI ONBOARD",
                                    fontSize = if (isCompactHeight) 10.5.sp else 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = TextPrimary
                                )
                                // Live Pulsing Pill
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(LalampahGreenLight)
                                        .padding(horizontal = 5.dp, vertical = 1.5.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(5.dp)
                                            .clip(CircleShape)
                                            .background(LalampahGreenDark.copy(alpha = liveAlpha))
                                    )
                                    Text(
                                        text = "LIVE",
                                        fontSize = 7.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = LalampahGreenDark
                                    )
                                }
                            }
                            if (!isCompactHeight) {
                                Text(
                                    text = "Pemantauan pembayaran tiket QRIS penumpang langsung dari kabin bus",
                                    fontSize = 9.5.sp,
                                    color = TextSecondary
                                )
                            }
                        }
                    }

                    // Revenue & Passenger Counter Badges
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(if (isCompactHeight) 5.dp else 8.dp)
                    ) {
                        // Total Transaksi Pill
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(SurfaceTint)
                                .border(1.dp, BorderStroke, RoundedCornerShape(6.dp))
                                .padding(horizontal = if (isCompactHeight) 6.dp else 8.dp, vertical = if (isCompactHeight) 2.5.dp else 4.dp)
                        ) {
                            Text(
                                text = "Transaksi:",
                                fontSize = if (isCompactHeight) 8.5.sp else 9.5.sp,
                                color = TextSecondary
                            )
                            Text(
                                text = "${transactions.size} Tiket",
                                fontSize = if (isCompactHeight) 9.5.sp else 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                        }

                        // Total Pendapatan Pill
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(LalampahGreenLight)
                                .border(1.dp, LalampahGreen.copy(alpha = 0.25f), RoundedCornerShape(6.dp))
                                .padding(horizontal = if (isCompactHeight) 6.dp else 8.dp, vertical = if (isCompactHeight) 2.5.dp else 4.dp)
                        ) {
                            Text(
                                text = "Akumulasi:",
                                fontSize = if (isCompactHeight) 8.5.sp else 9.5.sp,
                                color = LalampahGreenDark,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = formattedRevenue,
                                fontSize = if (isCompactHeight) 10.5.sp else 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = LalampahGreenDark
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(if (isCompactHeight) 4.dp else 8.dp))

                // 2. TABLE COLUMN HEADERS
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(6.dp))
                        .background(SurfaceTint)
                        .padding(horizontal = 8.dp, vertical = if (isCompactHeight) 3.dp else 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "WAKTU",
                        fontSize = if (isCompactHeight) 8.sp else 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextSecondary,
                        modifier = Modifier.weight(0.12f)
                    )
                    Text(
                        text = "KODE TIKET & IDENTITAS PENUMPANG",
                        fontSize = if (isCompactHeight) 8.sp else 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextSecondary,
                        modifier = Modifier.weight(0.35f)
                    )
                    Text(
                        text = "METODE BAYAR",
                        fontSize = if (isCompactHeight) 8.sp else 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextSecondary,
                        modifier = Modifier.weight(0.19f)
                    )
                    Text(
                        text = "HALTE NAIK",
                        fontSize = if (isCompactHeight) 8.sp else 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextSecondary,
                        modifier = Modifier.weight(0.19f)
                    )
                    Text(
                        text = "TARIF & STATUS",
                        fontSize = if (isCompactHeight) 8.sp else 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextSecondary,
                        modifier = Modifier.weight(0.15f)
                    )
                }

                Spacer(modifier = Modifier.height(if (isCompactHeight) 2.dp else 4.dp))

                val listState = rememberLazyListState()

                LaunchedEffect(transactions.firstOrNull()?.id) {
                    if (transactions.isNotEmpty()) {
                        listState.scrollToItem(0)
                    }
                }

                // 3. SCROLLABLE TRANSACTION ROWS WITH SCROLLBAR
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(end = if (transactions.size > 3) 8.dp else 0.dp),
                        verticalArrangement = Arrangement.spacedBy(if (isCompactHeight) 2.5.dp else 4.dp)
                    ) {
                        items(transactions, key = { it.id }) { tx ->
                            TransactionRowItem(tx = tx, isCompact = isCompactHeight)
                        }
                    }

                    // Sleek visible scrollbar indicator showing users that the list can be scrolled
                    if (transactions.size > 3) {
                        val firstVisibleIndex = listState.firstVisibleItemIndex
                        val visibleItemCount = listState.layoutInfo.visibleItemsInfo.size.coerceAtLeast(1)
                        val totalItemCount = transactions.size.coerceAtLeast(1)
                        val scrollFraction = (firstVisibleIndex.toFloat() / (totalItemCount - visibleItemCount).coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
                        val verticalBias = (scrollFraction * 2f) - 1f

                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .fillMaxHeight()
                                .width(4.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(Color(0xFFE2E8F0).copy(alpha = 0.8f))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight(0.35f)
                                    .fillMaxWidth()
                                    .align(BiasAlignment(horizontalBias = 0f, verticalBias = verticalBias))
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(LalampahBlue.copy(alpha = 0.7f))
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TransactionRowItem(tx: OnboardTransaction, isCompact: Boolean = false) {
    val methodColor = when {
        tx.paymentMethod.contains("BCA", ignoreCase = true) -> Color(0xFF005696)
        tx.paymentMethod.contains("GoPay", ignoreCase = true) -> Color(0xFF00AED6)
        tx.paymentMethod.contains("Mandiri", ignoreCase = true) -> Color(0xFF003082)
        tx.paymentMethod.contains("Dana", ignoreCase = true) -> Color(0xFF118EEA)
        tx.paymentMethod.contains("Shopee", ignoreCase = true) -> Color(0xFFEE4D2D)
        tx.paymentMethod.contains("OVO", ignoreCase = true) -> Color(0xFF4C3494)
        tx.paymentMethod.contains("BJB", ignoreCase = true) -> Color(0xFF0A6EBD)
        tx.paymentMethod.contains("BRI", ignoreCase = true) -> Color(0xFF00529C)
        tx.paymentMethod.contains("BNI", ignoreCase = true) -> Color(0xFFF15A24)
        tx.paymentMethod.contains("TRANSIT", ignoreCase = true) -> Color(0xFF059669)
        else -> LalampahBlue
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(6.dp))
            .background(BackgroundPure)
            .border(0.5.dp, BorderStroke.copy(alpha = 0.6f), RoundedCornerShape(6.dp))
            .padding(horizontal = 8.dp, vertical = if (isCompact) 3.5.dp else 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Waktu
        Text(
            text = tx.timestamp,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            color = TextPrimary,
            modifier = Modifier.weight(0.12f)
        )

        // Kode Tiket & Nama Penumpang (Username / NIP / USER ID / Pengguna Umum)
        Row(
            modifier = Modifier.weight(0.35f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(3.dp))
                    .background(LalampahBlueLight)
                    .padding(horizontal = 4.dp, vertical = 2.dp)
            ) {
                Text(
                    text = tx.ticketCode,
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = LalampahBlue
                )
            }

            Column(verticalArrangement = Arrangement.Center) {
                Text(
                    text = tx.passengerName,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (tx.isGuest) TextSecondary else TextPrimary,
                    maxLines = 1
                )
                if (!tx.userIdentifier.isNullOrBlank()) {
                    Text(
                        text = tx.userIdentifier,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        color = LalampahBlue,
                        maxLines = 1
                    )
                } else if (tx.isGuest) {
                    Text(
                        text = "Pengguna Umum",
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextMuted,
                        maxLines = 1
                    )
                }
            }
        }

        // Metode Bayar (QRIS + Bank/Wallet Badge)
        Row(
            modifier = Modifier.weight(0.19f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(methodColor.copy(alpha = 0.12f))
                    .border(0.5.dp, methodColor.copy(alpha = 0.4f), RoundedCornerShape(4.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = tx.paymentMethod,
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = methodColor,
                    maxLines = 1
                )
            }
        }

        // Halte Naik
        Row(
            modifier = Modifier.weight(0.19f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Place,
                contentDescription = null,
                tint = LalampahGreen,
                modifier = Modifier.size(11.dp)
            )
            Text(
                text = tx.halteName.replace("Halte ", ""),
                fontSize = 10.sp,
                color = TextSecondary,
                maxLines = 1
            )
        }

        // Tarif & Status Lunas
        Row(
            modifier = Modifier.weight(0.15f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            val fareText = if (tx.fare == 0L) "Rp 0 (GRATIS)" else "+ Rp " + NumberFormat.getNumberInstance(Locale("id", "ID")).format(tx.fare)
            val fareColor = if (tx.fare == 0L) Color(0xFF059669) else LalampahGreenDark

            Text(
                text = fareText,
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                color = fareColor,
                maxLines = 1
            )
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = "Lunas",
                tint = if (tx.fare == 0L) Color(0xFF059669) else LalampahGreen,
                modifier = Modifier.size(11.dp)
            )
        }
    }
}

package com.lalampah.display.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lalampah.display.ui.theme.*

@Composable
fun SimulationControlsBar(
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onSimulatePayment: () -> Unit,
    onSimulateApproachingStop: () -> Unit,
    onSimulateArrivedStop: () -> Unit,
    onNextStop: () -> Unit,
    onAdjustPassenger: (delta: Int) -> Unit,
    backendUrl: String,
    onUpdateBackendUrl: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier) {
        if (!isExpanded) {
            // Discreet floating button in bottom corner
            Box(
                modifier = Modifier
                    .shadow(3.dp, CircleShape)
                    .clip(CircleShape)
                    .background(BackgroundPure)
                    .border(1.dp, BorderStroke, CircleShape)
                    .clickable { onToggleExpand() }
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Tune,
                    contentDescription = "Buka Panel Simulasi",
                    tint = TextSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }
        } else {
            // Expanded Toolbar for Testing & Demonstrations
            Card(
                modifier = Modifier.shadow(8.dp, RoundedCornerShape(12.dp)),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = BackgroundPure),
                border = androidx.compose.foundation.BorderStroke(1.5.dp, LalampahGreen)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "🛠️ KONTROL SIMULASI DEMO HEAD UNIT",
                            color = LalampahGreenDark,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black
                        )
                        IconButton(
                            onClick = onToggleExpand,
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Tutup",
                                tint = TextSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    // Row of Action Buttons
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // 1. Simulate QRIS Pay
                        Button(
                            onClick = onSimulatePayment,
                            colors = ButtonDefaults.buttonColors(containerColor = LalampahGreen),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.Payment, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Tes Bayar QRIS (+1)", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        // 2. Simulate Approaching (<300m) with Speaker TTS
                        Button(
                            onClick = onSimulateApproachingStop,
                            colors = ButtonDefaults.buttonColors(containerColor = LalampahBlue),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.VolumeUp, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Tes Speaker (<300m)", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        // 3. Simulate Arrived at Stop
                        Button(
                            onClick = onSimulateArrivedStop,
                            colors = ButtonDefaults.buttonColors(containerColor = SurfaceTint),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            shape = RoundedCornerShape(8.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, BorderStroke)
                        ) {
                            Icon(Icons.Default.FmdGood, contentDescription = null, tint = TextPrimary, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Tiba di Halte", color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        // 4. Next Halte Step
                        Button(
                            onClick = onNextStop,
                            colors = ButtonDefaults.buttonColors(containerColor = SurfaceTint),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            shape = RoundedCornerShape(8.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, BorderStroke)
                        ) {
                            Icon(Icons.Default.SkipNext, contentDescription = null, tint = TextPrimary, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Halte Selanjutnya", color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        // 5. Passenger Adjusters
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            IconButton(
                                onClick = { onAdjustPassenger(-1) },
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(SurfaceTint)
                                    .border(1.dp, BorderStroke, RoundedCornerShape(6.dp))
                            ) {
                                Text("-", color = TextPrimary, fontWeight = FontWeight.Bold)
                            }
                            Text("Penumpang", color = TextSecondary, fontSize = 10.sp)
                            IconButton(
                                onClick = { onAdjustPassenger(+1) },
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(SurfaceTint)
                                    .border(1.dp, BorderStroke, RoundedCornerShape(6.dp))
                            ) {
                                Text("+", color = TextPrimary, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

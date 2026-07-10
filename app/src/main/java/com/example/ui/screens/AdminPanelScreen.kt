package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.viewmodel.VideoViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPanelScreen(
    viewModel: VideoViewModel,
    modifier: Modifier = Modifier
) {
    var platformSplitFee by remember { mutableStateOf(30f) }
    var enforceTwoFactor by remember { mutableStateOf(true) }
    var antiBotSensitivity by remember { mutableStateOf("High") }

    var flaggedReportsCount by remember { mutableStateOf(3) }
    var activeUsersCount by remember { mutableStateOf(142050) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0A0A0A)) // True Obsidian Background
            .padding(16.dp),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // --- 1. Admin Header ---
        item {
            Column {
                Text(
                    text = "ViewFlux Admin Panel",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF06B6D4) // Cyber Cyan logo
                )
                Text(
                    text = "System Infrastructure Control Panel",
                    fontSize = 12.sp,
                    color = Color(0xFF94A3B8) // Muted Slate
                )
            }
        }

        // --- 2. Live Platform Status Cards ---
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AdminStatCard(
                    title = "Active Global Users",
                    value = "$activeUsersCount",
                    icon = Icons.Filled.People,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                AdminStatCard(
                    title = "Flagged Reports",
                    value = "$flaggedReportsCount",
                    icon = Icons.Filled.Report,
                    color = Color.Red,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // --- 3. Content Moderation Review Queues ---
        item {
            Text(
                text = "Moderation Queue (AI & Reports)",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        if (flaggedReportsCount > 0) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF121212), RoundedCornerShape(16.dp))
                        .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(16.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Report #042 - User flagged spam comment",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Box(
                            modifier = Modifier
                                .background(Color.Red.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text("Pending Review", fontSize = 8.sp, color = Color.Red, fontWeight = FontWeight.Bold)
                        }
                    }

                    Text(
                        text = "Content: \"CHECK MY PROFILE TO WIN FREE CRUISE GIFTS EXTREMELY REAL 🎁❌\"",
                        fontSize = 11.sp,
                        color = Color(0xFF94A3B8)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { flaggedReportsCount = (flaggedReportsCount - 1).coerceAtLeast(0) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)), // solid modern Red button
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Ban & Delete", fontSize = 11.sp, color = Color.White)
                        }
                        OutlinedButton(
                            onClick = { flaggedReportsCount = (flaggedReportsCount - 1).coerceAtLeast(0) },
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Dismiss report", fontSize = 11.sp, color = Color(0xFF94A3B8))
                        }
                    }
                }
            }
        } else {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f))
                ) {
                    Text(
                        text = "Nice! Moderation queue is completely clean.",
                        fontSize = 12.sp,
                        modifier = Modifier.padding(20.dp),
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        // --- 4. System Settings (Revenue, Security) ---
        item {
            Text(
                text = "System Settings & Monetization Split",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF121212), RoundedCornerShape(16.dp))
                    .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(16.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Platform Split Fee Slider
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "Platform Revenue Split Fee", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Text(text = "${platformSplitFee.toInt()}%", fontSize = 12.sp, color = Color(0xFF06B6D4), fontWeight = FontWeight.Bold)
                    }
                    Slider(
                        value = platformSplitFee,
                        onValueChange = { platformSplitFee = it },
                        valueRange = 10f..50f,
                        colors = SliderDefaults.colors(
                            thumbColor = Color.White,
                            activeTrackColor = Color(0xFF06B6D4),
                            inactiveTrackColor = Color.White.copy(alpha = 0.1f)
                        )
                    )
                    Text(
                        text = "Adjust platform commission split on Ads and Channel memberships. Remainder (e.g. ${100 - platformSplitFee.toInt()}%) is creator payout.",
                        fontSize = 10.sp,
                        color = Color(0xFF94A3B8)
                    )
                }

                Divider(color = Color.White.copy(alpha = 0.05f))

                // Enforce Two-Factor Authentication Toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "Enforce Two-Factor Auth (2FA)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Text(text = "Require all creator and partner logins to authenticate via secure MFA.", fontSize = 10.sp, color = Color(0xFF94A3B8))
                    }
                    Switch(
                        checked = enforceTwoFactor,
                        onCheckedChange = { enforceTwoFactor = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = Color(0xFF06B6D4),
                            uncheckedThumbColor = Color(0xFF94A3B8),
                            uncheckedTrackColor = Color(0xFF1E293B)
                        )
                    )
                }

                Divider(color = Color.White.copy(alpha = 0.05f))

                // AI anti spam sensitivity
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = "AI Anti-Bot / Spam sensitivity", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Low", "Medium", "High").forEach { level ->
                            val isSelected = antiBotSensitivity == level
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(
                                        if (isSelected) Color(0xFF06B6D4) else Color(0xFF1E293B),
                                        RoundedCornerShape(8.dp)
                                    )
                                    .clickable { antiBotSensitivity = level }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = level,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.White else Color(0xFF94A3B8)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminStatCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF121212)), // Sophisticated Obsidian container
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)), // subtle outlines
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = value,
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                color = Color.White
            )
            Text(
                text = title,
                fontSize = 11.sp,
                color = Color(0xFF94A3B8)
            )
        }
    }
}

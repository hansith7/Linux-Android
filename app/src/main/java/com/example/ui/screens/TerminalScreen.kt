package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.DistroViewModel

@Composable
fun TerminalScreen(
    viewModel: DistroViewModel,
    onNavigateToGuide: () -> Unit,
    onNavigateToArchive: () -> Unit,
    modifier: Modifier = Modifier
) {
    val logs by viewModel.terminalLogs.collectAsState()
    val listState = rememberLazyListState()

    // Auto-scroll terminal when new logs are added
    LaunchedEffect(logs.size) {
        if (logs.isNotEmpty()) {
            listState.animateScrollToItem(logs.size - 1)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF090A0F)) // Extra dark terminal canvas
            .padding(16.dp)
    ) {
        // Build Status Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(RoundedCornerShape(50))
                        .background(
                            when (viewModel.buildState) {
                                "BUILDING" -> Color(0xFFFFA726)
                                "SUCCESS" -> Color(0xFF00E676)
                                else -> Color.Gray
                            }
                        )
                )
                Text(
                    text = when (viewModel.buildState) {
                        "BUILDING" -> "COMPILING DISTRO..."
                        "SUCCESS" -> "BUILD SUCCESSFUL"
                        else -> "COMPILER IDLE"
                    },
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                )
            }
            Text(
                text = "${(viewModel.buildProgress * 100).toInt()}%",
                style = MaterialTheme.typography.titleMedium.copy(
                    color = Color(0xFF00E676),
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Progress Bar
        LinearProgressIndicator(
            progress = { viewModel.buildProgress },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = Color(0xFF00E676),
            trackColor = Color(0xFF161A29)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Simulated Terminal Console Box
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0C0E14)),
            border = BorderStroke(1.5.dp, Color(0xFF1B2234)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Top Tab Style Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF141722))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.size(10.dp).clip(RoundedCornerShape(50)).background(Color(0xFFEF5350)))
                    Box(modifier = Modifier.size(10.dp).clip(RoundedCornerShape(50)).background(Color(0xFFFFCA28)))
                    Box(modifier = Modifier.size(10.dp).clip(RoundedCornerShape(50)).background(Color(0xFF66BB6A)))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "compiler@tuxforge:~/${viewModel.distroName.lowercase().replace(" ", "-")}",
                        color = Color.LightGray,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Divider(color = Color(0xFF1B2234))

                // Terminal Scrollable Logs
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(12.dp)
                        .testTag("terminal_logs_list"),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (logs.isEmpty()) {
                        item {
                            Text(
                                text = "tuxforge compiler v1.0.0 init\nWaiting for forge configuration inputs...",
                                color = Color.Gray,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 12.sp
                            )
                        }
                    } else {
                        items(logs) { log ->
                            val color = when {
                                log.startsWith("[SUCCESS]") -> Color(0xFF00E676)
                                log.startsWith("[ERROR]") -> Color(0xFFEF5350)
                                log.startsWith("[KERNEL]") -> Color(0xFF29B6F6)
                                log.startsWith("[DRIVERS]") -> Color(0xFFAB47BC)
                                log.startsWith("[DE]") -> Color(0xFFFFA726)
                                log.startsWith("[SYSTEM]") -> Color(0xFF26A69A)
                                else -> Color.LightGray
                            }
                            Text(
                                text = log,
                                color = color,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 12.sp,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
            }
        }

        // Post-Compile Options Card
        AnimatedVisibility(
            visible = viewModel.buildState == "SUCCESS",
            enter = fadeIn() + slideInVertically(initialOffsetY = { it / 2 })
        ) {
            Column {
                Spacer(modifier = Modifier.height(16.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF161A29)),
                    border = BorderStroke(1.5.dp, Color(0xFF00E676)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Success",
                                tint = Color(0xFF00E676)
                            )
                            Text(
                                text = "COMPILATION SUMMARY",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            )
                        }

                        Divider(color = Color(0xFF232D4B))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("ISO Image File:", color = Color.Gray, fontSize = 12.sp)
                            Text("${viewModel.distroName.lowercase().replace(" ", "_")}-1.0.iso", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Target Kernel:", color = Color.Gray, fontSize = 12.sp)
                            Text(viewModel.selectedKernel, color = Color.White, fontSize = 12.sp)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Desktop Workspace:", color = Color.Gray, fontSize = 12.sp)
                            Text(viewModel.selectedDesktop, color = Color.White, fontSize = 12.sp)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Shell Console:", color = Color.Gray, fontSize = 12.sp)
                            Text("GNU bash", color = Color(0xFF00E676), fontFamily = FontFamily.Monospace, fontSize = 12.sp)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Hardware Drivers:", color = Color.Gray, fontSize = 12.sp)
                            Text("First-Boot Auto-Config", color = Color(0xFF00E676), fontSize = 12.sp)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Checksum SHA256:", color = Color.Gray, fontSize = 12.sp)
                            Text(
                                text = viewModel.generatedChecksum,
                                color = Color.Gray,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // AI Loading or Success Action
                        if (viewModel.isGeneratingAiGuide) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF0C0E14)),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        color = Color(0xFF00E676),
                                        strokeWidth = 2.dp
                                    )
                                    Column {
                                        Text(
                                            text = "Gemini AI Compiler Active...",
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                        Text(
                                            text = "Compiling installation instructions & custom install.sh",
                                            color = Color.Gray,
                                            fontSize = 11.sp
                                        )
                                    }
                                }
                            }
                        } else {
                            Button(
                                onClick = onNavigateToGuide,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("deploy_guide_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E676)),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Icon(Icons.Default.Terminal, contentDescription = null, tint = Color(0xFF090A0F), modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("VIEW CUSTOM DEPLOY GUIDE & SCRIPTS", color = Color(0xFF090A0F), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Action Buttons at bottom
        Spacer(modifier = Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = {
                    viewModel.resetBuilder()
                    onNavigateToArchive()
                },
                modifier = Modifier
                    .weight(1f)
                    .testTag("terminal_view_archive_btn"),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.LightGray),
                border = BorderStroke(1.dp, Color(0xFF333D5B)),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Default.Folder, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Archive")
            }

            if (viewModel.buildState == "SUCCESS" || viewModel.buildState == "FAILED") {
                Button(
                    onClick = { viewModel.resetBuilder() },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("terminal_reforge_btn"),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E2843)),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Forge New", color = Color.White)
                }
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
    }
}

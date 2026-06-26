package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.DistroViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GuideScreen(
    viewModel: DistroViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val distro = viewModel.selectedDistroForDetails
    val context = LocalContext.current
    var selectedTab by remember { mutableStateOf(0) } // 0: README.md, 1: install.sh
    val scrollState = rememberScrollState()

    if (distro == null) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(Color(0xFF0F111A))
                .padding(32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(64.dp))
            Spacer(modifier = Modifier.height(16.dp))
            Text("No Distro Selected", color = Color.White, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(12.dp))
            Button(onClick = onBack, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E676))) {
                Text("Go to Forge Workspace", color = Color(0xFF0F111A))
            }
        }
        return
    }

    val readme = distro.readmeContent ?: "AI is currently compiling your documentation. Please wait..."
    val script = distro.installScriptContent ?: "# Script compiling. Please wait..."

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0F111A))
    ) {
        // Top Toolbar
        TopAppBar(
            title = {
                Column {
                    Text(
                        text = distro.name,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    )
                    Text(
                        text = "${distro.kernel} • ${distro.desktopEnvironment}",
                        style = MaterialTheme.typography.bodySmall.copy(color = Color.Gray)
                    )
                }
            },
            navigationIcon = {
                IconButton(onClick = onBack, modifier = Modifier.testTag("guide_back_btn")) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Color(0xFF161A29)
            )
        )

        // Prototype Key Security Warning (Required by Direct REST API guidelines)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFFFB300))
                .padding(horizontal = 16.dp, vertical = 6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = "Warning",
                    tint = Color(0xFF0F111A),
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "API Prototyping Mode: Keys are handled via local BuildConfig. Do not compile keys into production releases.",
                    color = Color(0xFF0F111A),
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    lineHeight = 12.sp
                )
            }
        }

        // Tab Selector for README vs SCRIPT
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = Color(0xFF141724),
            contentColor = Color(0xFF00E676),
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                    color = Color(0xFF00E676)
                )
            }
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                modifier = Modifier.testTag("tab_readme"),
                text = { Text("README.md", fontWeight = FontWeight.Bold, color = if (selectedTab == 0) Color(0xFF00E676) else Color.Gray) }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                modifier = Modifier.testTag("tab_script"),
                text = { Text("install.sh", fontWeight = FontWeight.Bold, color = if (selectedTab == 1) Color(0xFF00E676) else Color.Gray) }
            )
        }

        // Reader Area
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
            ) {
                // Main Content Block
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF161A29)),
                    border = BorderStroke(1.dp, Color(0xFF333D5B)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Box(modifier = Modifier.padding(16.dp)) {
                        if (selectedTab == 0) {
                            // Render README (simulate markdown layout beautifully)
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(
                                    text = distro.name.uppercase(),
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF00E676)
                                    )
                                )
                                Text(
                                    text = "ISO Master Deployment Manual",
                                    color = Color.LightGray,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Divider(color = Color(0xFF333D5B))
                                Text(
                                    text = readme,
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    lineHeight = 20.sp
                                )
                            }
                        } else {
                            // Render installation script in custom code block
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "#!/bin/bash",
                                    fontFamily = FontFamily.Monospace,
                                    color = Color(0xFF00E676),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                                Text(
                                    text = script,
                                    fontFamily = FontFamily.Monospace,
                                    color = Color(0xFF81C784),
                                    fontSize = 12.sp,
                                    lineHeight = 16.sp
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(80.dp)) // Extra space to scroll past the Floating Action Button
            }

            // Floating Action Button to Copy Content
            FloatingActionButton(
                onClick = {
                    val contentToCopy = if (selectedTab == 0) readme else script
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    val clip = ClipData.newPlainText("Linux Distro Forge Output", contentToCopy)
                    clipboard.setPrimaryClip(clip)
                    Toast.makeText(context, "Copied to Clipboard!", Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp)
                    .testTag("copy_code_fab"),
                containerColor = Color(0xFF00E676),
                contentColor = Color(0xFF0F111A)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = "Copy")
                    Text("Copy Code", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

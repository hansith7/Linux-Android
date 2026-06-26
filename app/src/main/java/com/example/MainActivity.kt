package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.FolderZip
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.DistroViewModel
import com.example.ui.screens.ArchiveScreen
import com.example.ui.screens.ForgeScreen
import com.example.ui.screens.GuideScreen
import com.example.ui.screens.TerminalScreen
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val viewModel: DistroViewModel = viewModel()
                var currentScreen by remember { mutableStateOf("FORGE") } // FORGE, TERMINAL, VAULT, GUIDE
                var previousScreen by remember { mutableStateOf("FORGE") }

                Scaffold(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFF0F111A)),
                    bottomBar = {
                        // Only show bottom navigation on primary tabs
                        if (currentScreen != "GUIDE") {
                            NavigationBar(
                                containerColor = Color(0xFF141722),
                                contentColor = Color(0xFF00E676),
                                modifier = Modifier
                                    .windowInsetsPadding(WindowInsets.navigationBars)
                                    .testTag("bottom_nav_bar")
                            ) {
                                NavigationBarItem(
                                    selected = currentScreen == "FORGE",
                                    onClick = { currentScreen = "FORGE" },
                                    modifier = Modifier.testTag("nav_item_forge"),
                                    icon = { Icon(Icons.Default.Build, contentDescription = "Forge") },
                                    label = { Text("Forge", color = if (currentScreen == "FORGE") Color(0xFF00E676) else Color.Gray) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = Color(0xFF090A0F),
                                        unselectedIconColor = Color.Gray,
                                        selectedTextColor = Color(0xFF00E676),
                                        unselectedTextColor = Color.Gray,
                                        indicatorColor = Color(0xFF00E676)
                                    )
                                )
                                NavigationBarItem(
                                    selected = currentScreen == "TERMINAL",
                                    onClick = { currentScreen = "TERMINAL" },
                                    modifier = Modifier.testTag("nav_item_terminal"),
                                    icon = { Icon(Icons.Default.Terminal, contentDescription = "Terminal") },
                                    label = { Text("Terminal", color = if (currentScreen == "TERMINAL") Color(0xFF00E676) else Color.Gray) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = Color(0xFF090A0F),
                                        unselectedIconColor = Color.Gray,
                                        selectedTextColor = Color(0xFF00E676),
                                        unselectedTextColor = Color.Gray,
                                        indicatorColor = Color(0xFF00E676)
                                    )
                                )
                                NavigationBarItem(
                                    selected = currentScreen == "VAULT",
                                    onClick = { currentScreen = "VAULT" },
                                    modifier = Modifier.testTag("nav_item_vault"),
                                    icon = { Icon(Icons.Default.FolderZip, contentDescription = "Vault") },
                                    label = { Text("Vault", color = if (currentScreen == "VAULT") Color(0xFF00E676) else Color.Gray) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = Color(0xFF090A0F),
                                        unselectedIconColor = Color.Gray,
                                        selectedTextColor = Color(0xFF00E676),
                                        unselectedTextColor = Color.Gray,
                                        indicatorColor = Color(0xFF00E676)
                                    )
                                )
                            }
                        }
                    },
                    contentWindowInsets = WindowInsets.statusBars
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        when (currentScreen) {
                            "FORGE" -> {
                                ForgeScreen(
                                    viewModel = viewModel,
                                    onNavigateToTerminal = { currentScreen = "TERMINAL" }
                                )
                            }
                            "TERMINAL" -> {
                                TerminalScreen(
                                    viewModel = viewModel,
                                    onNavigateToGuide = {
                                        previousScreen = "TERMINAL"
                                        currentScreen = "GUIDE"
                                    },
                                    onNavigateToArchive = { currentScreen = "VAULT" }
                                )
                            }
                            "VAULT" -> {
                                ArchiveScreen(
                                    viewModel = viewModel,
                                    onNavigateToGuide = {
                                        previousScreen = "VAULT"
                                        currentScreen = "GUIDE"
                                    }
                                )
                            }
                            "GUIDE" -> {
                                GuideScreen(
                                    viewModel = viewModel,
                                    onBack = { currentScreen = previousScreen }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

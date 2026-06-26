package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.DistroViewModel

data class DesktopOption(
    val name: String,
    val description: String,
    val icon: ImageVector,
    val detail: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ForgeScreen(
    viewModel: DistroViewModel,
    onNavigateToTerminal: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    
    val desktops = listOf(
        DesktopOption("KDE Plasma", "Rich, custom, modern desktop environment.", Icons.Default.DesktopWindows, "v6.1 - Highly modular"),
        DesktopOption("GNOME", "Sleek, minimalist, modern workflow UI.", Icons.Default.Dashboard, "v46 - Clean & gestures"),
        DesktopOption("LXQt", "Extremely lightweight, performance-focused.", Icons.Default.Settings, "v2.0 - Low resource usage"),
        DesktopOption("XFCE", "Classic, highly stable, and lightweight.", Icons.Default.DeveloperMode, "v4.18 - Rock solid reliability"),
        DesktopOption("Budgie", "Elegant, clean, aesthetic desktop layout.", Icons.Default.Window, "v10.9 - Modern Solus look"),
        DesktopOption("Cinnamon", "Traditional, polished, intuitive layout.", Icons.Default.Home, "v6.2 - Familiar desktop")
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0F111A)) // Sleek dark coding background
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {
        // Hero Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF161A29))
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.BuildCircle,
                    contentDescription = "Builder Icon",
                    tint = Color(0xFF00E676),
                    modifier = Modifier.size(48.dp)
                )
                Column {
                    Text(
                        text = "Distro Forge Engine",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    )
                    Text(
                        text = "Make custom Linux ISO images on-the-fly",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = Color.Gray
                        )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Section 1: Name Your Distribution
        Text(
            text = "1. Distribution Identity",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                color = Color(0xFF00E676)
            )
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = viewModel.distroName,
            onValueChange = { viewModel.distroName = it },
            label = { Text("Distro Name", color = Color.LightGray) },
            placeholder = { Text("e.g. MyTuxOS") },
            leadingIcon = { Icon(Icons.Default.DriveFileRenameOutline, contentDescription = null, tint = Color(0xFF00E676)) },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("distro_name_input"),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedBorderColor = Color(0xFF00E676),
                unfocusedBorderColor = Color(0xFF333D5B),
                focusedContainerColor = Color(0xFF161A29),
                unfocusedContainerColor = Color(0xFF161A29)
            )
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Section 2: Kernel Selection
        Text(
            text = "2. Linux Kernel Choice",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                color = Color(0xFF00E676)
            )
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            listOf("Linux Stable", "Linux LTS").forEach { kernel ->
                val isSelected = viewModel.selectedKernel == kernel
                Card(
                    onClick = { viewModel.selectedKernel = kernel },
                    modifier = Modifier
                        .weight(1f)
                        .height(100.dp)
                        .testTag("kernel_card_${kernel.replace(" ", "_")}"),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) Color(0xFF1E2843) else Color(0xFF161A29)
                    ),
                    border = BorderStroke(
                        width = 1.5.dp,
                        color = if (isSelected) Color(0xFF00E676) else Color(0xFF333D5B)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = if (kernel == "Linux LTS") Icons.Default.Shield else Icons.Default.Speed,
                            contentDescription = kernel,
                            tint = if (isSelected) Color(0xFF00E676) else Color.Gray,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = kernel,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Text(
                            text = if (kernel == "Linux LTS") "v6.6 (Recommended)" else "v6.12 (Latest)",
                            color = Color.Gray,
                            style = MaterialTheme.typography.bodySmall,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Section 3: Desktop Environment Choice
        Text(
            text = "3. Desktop Environment Workspace",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                color = Color(0xFF00E676)
            )
        )
        Spacer(modifier = Modifier.height(8.dp))
        
        // Render 2x3 Grid manually inside Column for ScrollState friendliness
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val rows = desktops.chunked(2)
            rows.forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowItems.forEach { option ->
                        val isSelected = viewModel.selectedDesktop == option.name
                        Card(
                            onClick = { viewModel.selectedDesktop = option.name },
                            modifier = Modifier
                                .weight(1f)
                                .height(115.dp)
                                .testTag("desktop_card_${option.name.lowercase().replace(" ", "_")}"),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) Color(0xFF1E2843) else Color(0xFF161A29)
                            ),
                            border = BorderStroke(
                                width = 1.5.dp,
                                color = if (isSelected) Color(0xFF00E676) else Color(0xFF333D5B)
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(8.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = option.icon,
                                        contentDescription = option.name,
                                        tint = if (isSelected) Color(0xFF00E676) else Color.LightGray,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = option.name,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                                Text(
                                    text = option.description,
                                    color = Color.Gray,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontSize = 11.sp,
                                    lineHeight = 13.sp,
                                    modifier = Modifier.weight(1f).padding(vertical = 4.dp)
                                )
                                Text(
                                    text = option.detail,
                                    color = Color(0xFF00E676),
                                    style = MaterialTheme.typography.bodySmall,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                    if (rowItems.size < 2) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Section 4: Shell Integration (Requirement 3: GNU bash)
        Text(
            text = "4. System Shell Integration",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                color = Color(0xFF00E676)
            )
        )
        Spacer(modifier = Modifier.height(8.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF161A29)),
            border = BorderStroke(1.dp, Color(0xFF333D5B)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF0F111A)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "$",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF00E676),
                        fontSize = 20.sp
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "GNU bash (Pre-configured Default)",
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Text(
                        text = "The system interactive shell is locked to GNU bash, precompiled with prompt visual presets and custom developer alias shortcuts.",
                        color = Color.Gray,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "Locked",
                    tint = Color.Gray,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Section 5: Driver Policy (Requirement 4: Drivers shall be installed on the first boot)
        Text(
            text = "5. First Boot Hardware Configuration",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                color = Color(0xFF00E676)
            )
        )
        Spacer(modifier = Modifier.height(8.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF161A29)),
            border = BorderStroke(1.dp, Color(0xFF333D5B)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.DirectionsCar,
                        contentDescription = "Drivers",
                        tint = Color(0xFF00E676),
                        modifier = Modifier.size(24.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "First-Boot Auto-Install",
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Text(
                            text = "Drivers will be dynamically configured and compiled automatically during the initial operating system startup.",
                            color = Color.Gray,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Switch(
                        checked = viewModel.driverAutoInstall,
                        onCheckedChange = { viewModel.driverAutoInstall = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color(0xFF0F111A),
                            checkedTrackColor = Color(0xFF00E676),
                            uncheckedThumbColor = Color.Gray,
                            uncheckedTrackColor = Color(0xFF161A29)
                        ),
                        modifier = Modifier.testTag("driver_switch")
                    )
                }

                if (viewModel.driverAutoInstall) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Divider(color = Color(0xFF333D5B))
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "GPU / Graphic Stack Drivers:",
                        color = Color.White,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    listOf(
                        "Generic All-In-One" to "Bundles open-source AMD/Intel, proprietary NVIDIA, and display mode setters.",
                        "NVIDIA Proprietary" to "Includes CUDA-capable proprietary nvidia-dkms kernel modules.",
                        "AMD/Intel Open-Source" to "Loads optimized Mesa, Vulkan, and VA-API hardware decoders."
                    ).forEach { (title, desc) ->
                        val isSelected = viewModel.selectedDrivers == title
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) Color(0xFF1E2843) else Color.Transparent)
                                .clickable { viewModel.selectedDrivers = title }
                                .padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            RadioButton(
                                selected = isSelected,
                                onClick = { viewModel.selectedDrivers = title },
                                colors = RadioButtonDefaults.colors(
                                    selectedColor = Color(0xFF00E676),
                                    unselectedColor = Color.Gray
                                )
                            )
                            Column {
                                Text(
                                    text = title,
                                    color = if (isSelected) Color(0xFF00E676) else Color.White,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    text = desc,
                                    color = Color.Gray,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Section 6: User Packages
        Text(
            text = "6. Optional Software Packages",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                color = Color(0xFF00E676)
            )
        )
        Spacer(modifier = Modifier.height(8.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF161A29)),
            border = BorderStroke(1.dp, Color(0xFF333D5B)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                PackageCheckboxRow(
                    title = "Developer Tools Suite",
                    subtitle = "Installs base-devel, git, python, docker, and vim",
                    checked = viewModel.includeDevTools,
                    onCheckedChange = { viewModel.includeDevTools = it },
                    tag = "pkg_dev_tools"
                )
                Divider(color = Color(0xFF22283A), modifier = Modifier.padding(vertical = 4.dp))
                PackageCheckboxRow(
                    title = "Media & Gaming Package",
                    subtitle = "Pre-packages Steam, VLC, OBS-Studio, and GIMP",
                    checked = viewModel.includeMediaGaming,
                    onCheckedChange = { viewModel.includeMediaGaming = it },
                    tag = "pkg_gaming"
                )
                Divider(color = Color(0xFF22283A), modifier = Modifier.padding(vertical = 4.dp))
                PackageCheckboxRow(
                    title = "Office & Productivity Suite",
                    subtitle = "Installs LibreOffice Suite and PDF annotation utilities",
                    checked = viewModel.includeOfficeSuite,
                    onCheckedChange = { viewModel.includeOfficeSuite = it },
                    tag = "pkg_office"
                )
                Divider(color = Color(0xFF22283A), modifier = Modifier.padding(vertical = 4.dp))
                PackageCheckboxRow(
                    title = "Enhanced Security Firewall",
                    subtitle = "Includes gufw, fail2ban, and audit daemon preset rules",
                    checked = viewModel.includeSecurityTools,
                    onCheckedChange = { viewModel.includeSecurityTools = it },
                    tag = "pkg_security"
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Action: Compile Custom ISO
        Button(
            onClick = {
                viewModel.startCompilation()
                onNavigateToTerminal()
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .testTag("compile_button"),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E676)),
            shape = RoundedCornerShape(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = null,
                    tint = Color(0xFF0F111A)
                )
                Text(
                    text = "FORGE CUSTOM LINUX ISO",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = Color(0xFF0F111A),
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                )
            }
        }
        
        Spacer(modifier = Modifier.height(48.dp))
    }
}

@Composable
fun PackageCheckboxRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    tag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = CheckboxDefaults.colors(
                checkedColor = Color(0xFF00E676),
                uncheckedColor = Color.Gray,
                checkmarkColor = Color(0xFF0F111A)
            ),
            modifier = Modifier.testTag(tag)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = subtitle,
                color = Color.Gray,
                style = MaterialTheme.typography.bodySmall,
                fontSize = 11.sp
            )
        }
    }
}

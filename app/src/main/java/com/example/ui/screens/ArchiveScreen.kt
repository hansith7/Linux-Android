package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DistroEntity
import com.example.ui.DistroViewModel

@Composable
fun ArchiveScreen(
    viewModel: DistroViewModel,
    onNavigateToGuide: () -> Unit,
    modifier: Modifier = Modifier
) {
    val distros by viewModel.allDistros.collectAsState()
    var distroToDelete by remember { mutableStateOf<DistroEntity?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0F111A)) // Slate Dark Theme
            .padding(16.dp)
    ) {
        // Page Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Default.FolderZip,
                contentDescription = null,
                tint = Color(0xFF00E676),
                modifier = Modifier.size(32.dp)
            )
            Text(
                text = "ISO Archive Vault",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            )
        }
        Text(
            text = "Browse and manage your built Linux distribution images",
            style = MaterialTheme.typography.bodySmall.copy(color = Color.Gray),
            modifier = Modifier.padding(start = 44.dp, bottom = 16.dp)
        )

        Divider(color = Color(0xFF22283A))
        Spacer(modifier = Modifier.height(12.dp))

        if (distros.isEmpty()) {
            // Elegant Empty State
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(32.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(RoundedCornerShape(40))
                        .background(Color(0xFF161A29)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.CloudQueue,
                        contentDescription = "Empty",
                        tint = Color.Gray,
                        modifier = Modifier.size(40.dp)
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "No ISO Images Built Yet",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    ),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Go to the Distro Forge workspace, configure your specs, and click compile to craft your custom operating system image.",
                    style = MaterialTheme.typography.bodyMedium.copy(color = Color.Gray),
                    textAlign = TextAlign.Center,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
            }
        } else {
            // Distros list
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .testTag("archive_list"),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(distros, key = { it.id }) { distro ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("distro_card_${distro.id}"),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF161A29)),
                        border = BorderStroke(1.dp, Color(0xFF333D5B)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Row 1: Title and Delete icon
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Album,
                                        contentDescription = "ISO Image",
                                        tint = Color(0xFF00E676),
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = distro.name,
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    )
                                }
                                IconButton(
                                    onClick = { distroToDelete = distro },
                                    modifier = Modifier
                                        .size(32.dp)
                                        .testTag("delete_distro_${distro.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Delete",
                                        tint = Color(0xFFEF5350),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }

                            Divider(color = Color(0xFF22283A))

                            // Grid of properties
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                PropertyRow("Kernel Option:", distro.kernel, Icons.Default.Shield)
                                PropertyRow("Desktop WS:", distro.desktopEnvironment, Icons.Default.DesktopWindows)
                                PropertyRow("System Shell:", distro.shell, Icons.Default.Terminal, isBash = true)
                                PropertyRow("Hardware Driver:", if (distro.driverInstaller) "First Boot Autoconfig (${distro.gpuDrivers})" else "No Autoconfig", Icons.Default.DirectionsCar)
                            }

                            Divider(color = Color(0xFF22283A))

                            // Metadata & Action Button
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        text = "${distro.isoSizeMb} MB • ISO Image",
                                        color = Color.Gray,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = distro.formattedDate,
                                        color = Color.Gray,
                                        fontSize = 11.sp
                                    )
                                }

                                Button(
                                    onClick = {
                                        viewModel.selectedDistroForDetails = distro
                                        onNavigateToGuide()
                                    },
                                    modifier = Modifier
                                        .height(36.dp)
                                        .testTag("view_details_${distro.id}"),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E2843)),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ArrowForward,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Explore ISO", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Delete Confirmation Dialog
    if (distroToDelete != null) {
        AlertDialog(
            onDismissRequest = { distroToDelete = null },
            title = { Text("Delete Distribution?", color = Color.White) },
            text = { Text("Are you sure you want to permanently delete '${distroToDelete?.name}' from your vault storage?", color = Color.LightGray) },
            confirmButton = {
                TextButton(
                    onClick = {
                        distroToDelete?.let { viewModel.deleteDistro(it) }
                        distroToDelete = null
                    },
                    modifier = Modifier.testTag("confirm_delete_btn")
                ) {
                    Text("Delete", color = Color(0xFFEF5350), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { distroToDelete = null },
                    modifier = Modifier.testTag("dismiss_delete_btn")
                ) {
                    Text("Cancel", color = Color.LightGray)
                }
            },
            containerColor = Color(0xFF161A29)
        )
    }
}

@Composable
fun PropertyRow(
    label: String,
    value: String,
    icon: ImageVector,
    isBash: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (isBash) Color(0xFF00E676) else Color.Gray,
            modifier = Modifier.size(14.dp)
        )
        Text(
            text = label,
            color = Color.Gray,
            fontSize = 12.sp,
            modifier = Modifier.width(100.dp)
        )
        Text(
            text = value,
            color = if (isBash) Color(0xFF00E676) else Color.White,
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp,
            fontFamily = if (isBash) FontFamily.Monospace else FontFamily.Default
        )
    }
}

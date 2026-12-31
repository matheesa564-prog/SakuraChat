package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.LaptopMac
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.TabletMac
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.LinkedDeviceEntity
import com.example.ui.components.AnimeQrCodeCard
import com.example.ui.theme.LocalSakuraColors
import com.example.ui.theme.SakuraPink
import kotlin.random.Random

@Composable
fun LinkedDevicesScreen(
    devices: List<LinkedDeviceEntity>,
    onBack: () -> Unit,
    onLinkDevice: (name: String, platform: String, browser: String) -> Unit,
    onUnlinkDevice: (LinkedDeviceEntity) -> Unit
) {
    BackHandler { onBack() }
    val extended = LocalSakuraColors.current
    var showLinkDialog by remember { mutableStateOf(false) }
    var showCodeDialog by remember { mutableStateOf(false) }
    var confirmUnlink by remember { mutableStateOf<LinkedDeviceEntity?>(null) }
    var qrSeed by remember { mutableStateOf("sakura_web_01") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 2.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 4.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("linked_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
                Text("Linked Devices", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        AnimeQrCodeCard(seed = qrSeed)
                        Spacer(Modifier.height(16.dp))
                        Text(
                            text = "Use SakuraChat on other devices",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Manage local linked desktop, tablet, and browser sessions. Scan a QR code or pair with a 6-digit code.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(16.dp))
                        Button(
                            onClick = { showLinkDialog = true },
                            shape = RoundedCornerShape(22.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("link_device_button")
                        ) {
                            Icon(Icons.Rounded.QrCodeScanner, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Link a Device", fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = {
                                qrSeed = "sakura_${System.currentTimeMillis()}"
                                showCodeDialog = true
                            },
                            shape = RoundedCornerShape(22.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Icon(Icons.Rounded.Link, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Link with pairing code")
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Device Status (${devices.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }

            items(devices, key = { it.id }) { device ->
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = when (device.platform) {
                                    "MacBook" -> Icons.Rounded.LaptopMac
                                    "iPad" -> Icons.Rounded.TabletMac
                                    else -> Icons.Rounded.Computer
                                },
                                contentDescription = device.platform,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(device.deviceName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                if (device.active) {
                                    Spacer(Modifier.width(6.dp))
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(extended.onlineGreen)
                                    )
                                }
                            }
                            Text(
                                "${device.browser} • ${device.location}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                device.lastActive,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (device.active) extended.onlineGreen else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { confirmUnlink = device }) {
                            Icon(Icons.Rounded.Logout, contentDescription = "Unlink device", tint = extended.missedRed)
                        }
                    }
                }
            }
        }
    }

    if (showLinkDialog) {
        var name by remember { mutableStateOf("") }
        var platform by remember { mutableStateOf("Windows") }
        AlertDialog(
            onDismissRequest = { showLinkDialog = false },
            title = { Text("Link New Device") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Device label") },
                        placeholder = { Text("e.g. Home Desktop") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Windows", "MacBook", "iPad").forEach { p ->
                            FilterChip(
                                selected = platform == p,
                                onClick = { platform = p },
                                label = { Text(p) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val browser = when (platform) {
                        "MacBook" -> "Safari • Sakura Desktop"
                        "iPad" -> "Safari • Sakura Tablet"
                        else -> "Chrome • Sakura Web"
                    }
                    onLinkDevice(name.ifBlank { "$platform Device" }, platform, browser)
                    showLinkDialog = false
                }) { Text("Link Now") }
            },
            dismissButton = { TextButton(onClick = { showLinkDialog = false }) { Text("Cancel") } }
        )
    }

    if (showCodeDialog) {
        val code = remember(qrSeed) {
            val digits = List(8) { Random.nextInt(0, 10) }.joinToString("")
            "${digits.take(4)}-${digits.drop(4)}"
        }
        AlertDialog(
            onDismissRequest = { showCodeDialog = false },
            title = { Text("Pairing Code") },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        "Enter this code on SakuraChat Web or Desktop:",
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(14.dp))
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = code,
                            style = MaterialTheme.typography.headlineMedium,
                            color = SakuraPink,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)
                        )
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    onLinkDevice("Sakura Web ($code)", "Windows", "Chrome • Paired via code")
                    showCodeDialog = false
                }) { Text("Mark Paired") }
            },
            dismissButton = { TextButton(onClick = { showCodeDialog = false }) { Text("Close") } }
        )
    }

    confirmUnlink?.let { device ->
        AlertDialog(
            onDismissRequest = { confirmUnlink = null },
            title = { Text("Log out device?") },
            text = { Text("Remove \"${device.deviceName}\" from your linked devices list?") },
            confirmButton = {
                Button(
                    onClick = {
                        onUnlinkDevice(device)
                        confirmUnlink = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = extended.missedRed)
                ) { Text("Log Out", color = Color.White) }
            },
            dismissButton = { TextButton(onClick = { confirmUnlink = null }) { Text("Cancel") } }
        )
    }
}

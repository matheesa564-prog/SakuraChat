package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FontDownload
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.AppWallpaper
import com.example.data.MessageEntity
import com.example.data.UserPrefs
import com.example.ui.components.AnimeAvatar
import com.example.ui.components.AnimeWallpaperBackground
import com.example.ui.components.formatChatTimestamp
import com.example.ui.theme.AvatarPalette
import com.example.ui.theme.LocalSakuraColors
import com.example.ui.theme.SakuraPink

@Composable
fun SettingsScreen(
    prefs: UserPrefs,
    linkedCount: Int,
    starredCount: Int,
    onBack: () -> Unit,
    onUpdateProfile: (name: String, about: String, emoji: String, colorIdx: Int) -> Unit,
    onOpenLinkedDevices: () -> Unit,
    onOpenWallpapers: () -> Unit,
    onOpenStarred: () -> Unit,
    onToggleDarkTheme: (Boolean) -> Unit,
    onToggleRoundedFont: (Boolean) -> Unit,
    onTogglePetals: (Boolean) -> Unit,
    onToggleReadReceipts: (Boolean) -> Unit,
    onToggleLastSeen: (Boolean) -> Unit,
    onToggleDisappearing: (Boolean) -> Unit,
    onToggleAppLock: (Boolean) -> Unit
) {
    BackHandler { onBack() }
    var showEditProfile by remember { mutableStateOf(false) }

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
                IconButton(onClick = onBack, modifier = Modifier.testTag("settings_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
                Text("Settings", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Profile Card
            item {
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(26.dp))
                        .clickable { showEditProfile = true }
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AnimeAvatar(prefs.avatarEmoji, prefs.avatarColorIndex, size = 64.dp, isOnline = true)
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(prefs.displayName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text(
                                prefs.about,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2
                            )
                        }
                        Icon(Icons.Rounded.Edit, contentDescription = "Edit profile", tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }

            // Shortcuts
            item {
                Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surfaceContainerLow) {
                    Column(modifier = Modifier.padding(vertical = 6.dp)) {
                        SettingsNavRow(
                            icon = Icons.Rounded.Wallpaper,
                            title = "Anime Wallpapers",
                            subtitle = AppWallpaper.fromId(prefs.wallpaperId).label,
                            onClick = onOpenWallpapers
                        )
                        SettingsNavRow(
                            icon = Icons.Rounded.Devices,
                            title = "Linked Devices",
                            subtitle = "$linkedCount connected",
                            onClick = onOpenLinkedDevices
                        )
                        SettingsNavRow(
                            icon = Icons.Rounded.Star,
                            title = "Starred Messages",
                            subtitle = "$starredCount saved",
                            onClick = onOpenStarred
                        )
                    }
                }
            }

            // Appearance & iOS Typography
            item {
                Text("Appearance & Style", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(start = 6.dp))
                Spacer(Modifier.height(6.dp))
                Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surfaceContainerLow) {
                    Column(modifier = Modifier.padding(vertical = 6.dp)) {
                        SettingsToggleRow(Icons.Rounded.DarkMode, "Midnight Kyoto Dark Theme", "Switch between Dark & Sakura Light", prefs.darkTheme, onToggleDarkTheme)
                        SettingsToggleRow(Icons.Rounded.FontDownload, "iOS Rounded Font", "Nunito Rounded vs Clean Jakarta Sans", prefs.useIosRoundedFont, onToggleRoundedFont)
                        SettingsToggleRow(Icons.Rounded.AutoAwesome, "Floating Sakura Petals", "Animated falling blossoms in chats", prefs.petalsEnabled, onTogglePetals)
                    }
                }
            }

            // Privacy
            item {
                Text("Privacy & Security", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(start = 6.dp))
                Spacer(Modifier.height(6.dp))
                Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surfaceContainerLow) {
                    Column(modifier = Modifier.padding(vertical = 6.dp)) {
                        SettingsToggleRow(Icons.Rounded.DoneAll, "Read Receipts", "Show cyan double-ticks when read", prefs.readReceipts, onToggleReadReceipts)
                        SettingsToggleRow(Icons.Rounded.Timer, "Disappearing Default", "Auto-enable 24h timer for new chats", prefs.disappearingDefault, onToggleDisappearing)
                        SettingsToggleRow(Icons.Rounded.Lock, "Show Last Seen", "Allow friends to see activity status", prefs.showLastSeen, onToggleLastSeen)
                        SettingsToggleRow(Icons.Rounded.Lock, "App Lock Preview", "Require unlock toggle (local preview)", prefs.appLockPreview, onToggleAppLock)
                    }
                }
            }
        }
    }

    if (showEditProfile) {
        var name by remember { mutableStateOf(prefs.displayName) }
        var about by remember { mutableStateOf(prefs.about) }
        var emoji by remember { mutableStateOf(prefs.avatarEmoji) }
        var colorIdx by remember { mutableIntStateOf(prefs.avatarColorIndex) }
        val emojis = listOf("🦊", "🌸", "⚡", "🌙", "🐉", "🎧", "🦋", "⛩️")
        AlertDialog(
            onDismissRequest = { showEditProfile = false },
            title = { Text("Edit Profile") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(name, { name = it }, label = { Text("Display name") }, singleLine = true, shape = RoundedCornerShape(14.dp))
                    OutlinedTextField(about, { about = it }, label = { Text("About") }, maxLines = 2, shape = RoundedCornerShape(14.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(emojis) { e ->
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(if (e == emoji) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer)
                                    .clickable { emoji = e },
                                contentAlignment = Alignment.Center
                            ) { Text(e, fontSize = 22.sp) }
                        }
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(AvatarPalette.size) { idx ->
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(Brush.linearGradient(AvatarPalette[idx]))
                                    .then(if (idx == colorIdx) Modifier.border(3.dp, Color.White, CircleShape) else Modifier)
                                    .clickable { colorIdx = idx }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    onUpdateProfile(name, about, emoji, colorIdx)
                    showEditProfile = false
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showEditProfile = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun SettingsNavRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = title, tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun SettingsToggleRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = title, tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
fun WallpapersScreen(
    prefs: UserPrefs,
    onBack: () -> Unit,
    onSelectWallpaper: (AppWallpaper) -> Unit,
    onChangeDim: (Float) -> Unit,
    onTogglePetals: (Boolean) -> Unit
) {
    BackHandler { onBack() }
    val extended = LocalSakuraColors.current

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
                IconButton(onClick = onBack, modifier = Modifier.testTag("wallpaper_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
                Text("Anime Wallpapers", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Live chat preview card
            Surface(
                shape = RoundedCornerShape(26.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(175.dp)
            ) {
                AnimeWallpaperBackground(
                    wallpaperId = prefs.wallpaperId,
                    dimAlpha = prefs.wallpaperDim,
                    petalsEnabled = prefs.petalsEnabled,
                    petalCount = 12
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.Center
                    ) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = extended.bubbleIncoming
                        ) {
                            Text(
                                "This anime theme looks unreal! 🌸",
                                color = extended.bubbleIncomingText,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = extended.bubbleOutgoing,
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Text(
                                "SakuraChat hits different ✨",
                                color = extended.bubbleOutgoingText,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }

            // Dim slider
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Contrast Dim", style = MaterialTheme.typography.labelLarge, modifier = Modifier.width(105.dp))
                Slider(
                    value = prefs.wallpaperDim,
                    onValueChange = onChangeDim,
                    valueRange = 0.15f..0.75f,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text("Floating Sakura Petals", style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
                Switch(checked = prefs.petalsEnabled, onCheckedChange = onTogglePetals)
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(AppWallpaper.entries) { wall ->
                    val selected = wall.id == prefs.wallpaperId
                    Box(
                        modifier = Modifier
                            .aspectRatio(0.75f)
                            .clip(RoundedCornerShape(22.dp))
                            .border(
                                width = if (selected) 3.dp else 1.dp,
                                color = if (selected) SakuraPink else MaterialTheme.colorScheme.outlineVariant,
                                shape = RoundedCornerShape(22.dp)
                            )
                            .clickable { onSelectWallpaper(wall) }
                            .testTag("wallpaper_card_${wall.id}")
                    ) {
                        if (wall.drawableRes != null) {
                            AsyncImage(
                                model = wall.drawableRes,
                                contentDescription = wall.label,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else if (wall == AppWallpaper.GRADIENT_VELVET) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(listOf(Color(0xFF281242), Color(0xFF4A1A4C), Color(0xFF13223F)))
                                    )
                            )
                        } else {
                            Box(modifier = Modifier.fillMaxSize().background(Color(0xFF0E0B1A)))
                        }
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .background(Color(0xB30E0B1A))
                                .padding(10.dp)
                        ) {
                            Column {
                                Text(wall.label, color = Color.White, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                                Text(wall.subtitle, color = Color(0xFFD9CFEF), style = MaterialTheme.typography.labelSmall)
                            }
                        }
                        if (selected) {
                            Icon(
                                Icons.Rounded.CheckCircle,
                                contentDescription = "Selected",
                                tint = SakuraPink,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(10.dp)
                                    .size(26.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StarredMessagesScreen(
    messages: List<MessageEntity>,
    onBack: () -> Unit,
    onUnstar: (MessageEntity) -> Unit
) {
    BackHandler { onBack() }
    val extended = LocalSakuraColors.current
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
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
                Text("Starred Messages", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
        }
        if (messages.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Rounded.Star, contentDescription = null, tint = extended.goldStar, modifier = Modifier.size(48.dp))
                    Spacer(Modifier.height(8.dp))
                    Text("No starred messages yet", style = MaterialTheme.typography.titleMedium)
                    Text("Long-press any message to star it", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        } else {
            LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(messages, key = { it.id }) { msg ->
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(msg.senderName, style = MaterialTheme.typography.labelMedium, color = SakuraPink, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(2.dp))
                                Text(msg.text, style = MaterialTheme.typography.bodyLarge)
                                Text(formatChatTimestamp(msg.timestamp), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            IconButton(onClick = { onUnstar(msg) }) {
                                Icon(Icons.Rounded.Star, contentDescription = "Remove star", tint = extended.goldStar)
                            }
                        }
                    }
                }
            }
        }
    }
}

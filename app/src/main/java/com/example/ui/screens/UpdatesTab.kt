package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.AppWallpaper
import com.example.data.ChannelEntity
import com.example.data.StatusEntity
import com.example.data.UserPrefs
import com.example.ui.components.AnimeAvatar
import com.example.ui.components.AnimeWallpaperBackground
import com.example.ui.components.formatChatTimestamp
import com.example.ui.theme.SakuraPink

@Composable
fun UpdatesTab(
    prefs: UserPrefs,
    statuses: List<StatusEntity>,
    channels: List<ChannelEntity>,
    onOpenStatus: (StatusEntity) -> Unit,
    onAddStatus: (caption: String, wallpaperId: String, mediaUri: String?) -> Unit,
    onToggleChannelFollow: (ChannelEntity) -> Unit,
    contentPadding: PaddingValues
) {
    var showCreateStatus by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("updates_list"),
        contentPadding = PaddingValues(
            top = contentPadding.calculateTopPadding() + 8.dp,
            bottom = contentPadding.calculateBottomPadding() + 96.dp
        )
    ) {
        item {
            Text(
                text = "Status",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
            )
        }

        // My Status card
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .clickable { showCreateStatus = true }
                    .testTag("my_status_card"),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                shape = RoundedCornerShape(22.dp)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box {
                        AnimeAvatar(
                            emoji = prefs.avatarEmoji,
                            colorIndex = prefs.avatarColorIndex,
                            size = 56.dp
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary)
                                .border(2.dp, MaterialTheme.colorScheme.surfaceContainerLow, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Rounded.Add,
                                contentDescription = "Add status",
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("My Status", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            "Tap to share an anime story or photo ✨",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Status rings row
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(statuses, key = { it.id }) { status ->
                    val wallpaper = AppWallpaper.fromId(status.wallpaperId)
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .width(82.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onOpenStatus(status) }
                            .padding(vertical = 4.dp)
                            .testTag("status_item_${status.id}")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(74.dp)
                                .clip(RoundedCornerShape(22.dp))
                                .border(
                                    width = 2.5.dp,
                                    brush = if (!status.viewed) Brush.linearGradient(
                                        listOf(SakuraPink, Color(0xFFFFB86B), Color(0xFFB388FF))
                                    ) else Brush.linearGradient(
                                        listOf(Color.Gray.copy(alpha = 0.5f), Color.Gray.copy(alpha = 0.4f))
                                    ),
                                    shape = RoundedCornerShape(22.dp)
                                )
                                .padding(4.dp)
                                .clip(RoundedCornerShape(18.dp))
                        ) {
                            if (status.mediaUri != null) {
                                AsyncImage(
                                    model = Uri.parse(status.mediaUri),
                                    contentDescription = status.authorName,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else if (wallpaper.drawableRes != null) {
                                AsyncImage(
                                    model = wallpaper.drawableRes,
                                    contentDescription = wallpaper.label,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(MaterialTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(status.avatarEmoji, fontSize = 26.sp)
                                }
                            }
                            Text(
                                text = status.avatarEmoji,
                                fontSize = 18.sp,
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(4.dp)
                            )
                        }
                        Spacer(Modifier.height(5.dp))
                        Text(
                            text = status.authorName.substringBefore(" "),
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            fontWeight = if (!status.viewed) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }
        }

        // Anime Channels
        item {
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Channels",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
            )
        }

        items(channels, key = { it.id }) { channel ->
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 5.dp),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AnimeAvatar(
                        emoji = channel.avatarEmoji,
                        colorIndex = channel.avatarColorIndex,
                        size = 50.dp
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = channel.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (channel.verified) {
                                Spacer(Modifier.width(4.dp))
                                Icon(
                                    Icons.Rounded.Verified,
                                    contentDescription = "Verified",
                                    tint = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                        Text(
                            text = channel.latestUpdate,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = channel.followersCount,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    FilledTonalButton(
                        onClick = { onToggleChannelFollow(channel) },
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = if (channel.followed) MaterialTheme.colorScheme.surfaceContainerHigh
                            else MaterialTheme.colorScheme.primaryContainer
                        )
                    ) {
                        Text(if (channel.followed) "Following" else "Follow", maxLines = 1)
                    }
                }
            }
        }
    }

    if (showCreateStatus) {
        CreateStatusDialog(
            onDismiss = { showCreateStatus = false },
            onPost = { caption, wallpaperId, uri ->
                showCreateStatus = false
                onAddStatus(caption, wallpaperId, uri)
            }
        )
    }
}

@Composable
private fun CreateStatusDialog(
    onDismiss: () -> Unit,
    onPost: (String, String, String?) -> Unit
) {
    var caption by remember { mutableStateOf("") }
    var selectedWallpaper by remember { mutableStateOf(AppWallpaper.SAKURA_NIGHT) }
    var pickedUri by remember { mutableStateOf<Uri?>(null) }
    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) pickedUri = uri
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Share Anime Status") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = caption,
                    onValueChange = { caption = it },
                    placeholder = { Text("What's on your mind? 🌸") },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Background", style = MaterialTheme.typography.labelMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(AppWallpaper.entries.filter { it.drawableRes != null }) { wall ->
                        val active = wall == selectedWallpaper && pickedUri == null
                        Box(
                            modifier = Modifier
                                .size(width = 64.dp, height = 88.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .then(
                                    if (active) Modifier.border(2.5.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(14.dp))
                                    else Modifier
                                )
                                .clickable {
                                    pickedUri = null
                                    selectedWallpaper = wall
                                }
                        ) {
                            AsyncImage(
                                model = wall.drawableRes,
                                contentDescription = wall.label,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
                TextButton(
                    onClick = {
                        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    }
                ) {
                    Icon(Icons.Rounded.Image, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(if (pickedUri != null) "Photo selected ✓" else "Or pick photo from gallery")
                }
            }
        },
        confirmButton = {
            Button(onClick = { onPost(caption, selectedWallpaper.id, pickedUri?.toString()) }) {
                Text("Post")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun StatusViewerScreen(
    status: StatusEntity,
    onLike: () -> Unit,
    onClose: () -> Unit
) {
    BackHandler { onClose() }
    val progress = remember(status.id) { Animatable(0f) }

    LaunchedEffect(status.id) {
        progress.animateTo(1f, animationSpec = tween(durationMillis = 6500, easing = LinearEasing))
        onClose()
    }

    AnimeWallpaperBackground(
        wallpaperId = status.wallpaperId,
        dimAlpha = 0.25f,
        petalsEnabled = true,
        petalCount = 22
    ) {
        if (status.mediaUri != null) {
            AsyncImage(
                model = Uri.parse(status.mediaUri),
                contentDescription = status.caption,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.28f))
            )
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(16.dp)
        ) {
            LinearProgressIndicator(
                progress = { progress.value },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = SakuraPink,
                trackColor = Color.White.copy(alpha = 0.35f)
            )
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                AnimeAvatar(
                    emoji = status.avatarEmoji,
                    colorIndex = status.avatarColorIndex,
                    size = 44.dp
                )
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(status.authorName, color = Color.White, fontWeight = FontWeight.Bold)
                    Text(
                        formatChatTimestamp(status.timestamp),
                        color = Color.White.copy(alpha = 0.8f),
                        style = MaterialTheme.typography.labelSmall
                    )
                }
                IconButton(onClick = onClose) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close status", tint = Color.White)
                }
            }
            Spacer(Modifier.weight(1f))
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color(0xAA120D24),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = status.caption,
                    color = Color.White,
                    style = MaterialTheme.typography.headlineSmall,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(22.dp)
                )
            }
            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onLike,
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SakuraPink)
                ) {
                    Icon(Icons.Rounded.Favorite, contentDescription = "Like status", tint = Color.White)
                    Spacer(Modifier.width(8.dp))
                    Text("Send Heart • ${status.likes}", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

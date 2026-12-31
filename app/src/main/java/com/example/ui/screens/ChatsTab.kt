package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.GroupAdd
import androidx.compose.material.icons.rounded.MarkChatUnread
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Unarchive
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ChatEntity
import com.example.data.ChatType
import com.example.data.SakuraDatabase
import com.example.ui.components.AnimeAvatar
import com.example.ui.components.ReadReceiptIcon
import com.example.ui.components.SakuraAiRing
import com.example.ui.components.TypingDots
import com.example.ui.components.formatChatTimestamp
import com.example.ui.theme.AvatarPalette
import com.example.ui.theme.LocalSakuraColors
import com.example.viewmodel.ChatFilter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatsTab(
    chats: List<ChatEntity>,
    typingChatIds: Set<String>,
    selectedFilter: ChatFilter,
    searchQuery: String,
    showArchived: Boolean,
    onSelectFilter: (ChatFilter) -> Unit,
    onSearchChange: (String) -> Unit,
    onToggleArchived: () -> Unit,
    onOpenChat: (ChatEntity) -> Unit,
    onOpenAi: () -> Unit,
    onTogglePin: (ChatEntity) -> Unit,
    onToggleMute: (ChatEntity) -> Unit,
    onToggleArchive: (ChatEntity) -> Unit,
    onToggleFavorite: (ChatEntity) -> Unit,
    onToggleMarkUnread: (ChatEntity) -> Unit,
    onDeleteChat: (String) -> Unit,
    showNewChatDialog: Boolean,
    onDismissNewChat: () -> Unit,
    onCreateChat: (name: String, emoji: String, colorIndex: Int, type: ChatType) -> Unit,
    contentPadding: PaddingValues
) {
    val extended = LocalSakuraColors.current
    var menuTarget by remember { mutableStateOf<ChatEntity?>(null) }

    val archivedChats = remember(chats) { chats.filter { it.archived } }
    val visibleChats = remember(chats, selectedFilter, searchQuery, showArchived) {
        val base = if (showArchived) archivedChats else chats.filter { !it.archived && it.id != SakuraDatabase.AI_CHAT_ID }
        base.filter { chat ->
            val matchFilter = when (selectedFilter) {
                ChatFilter.ALL -> true
                ChatFilter.UNREAD -> chat.unreadCount > 0
                ChatFilter.FAVORITES -> chat.favorite
                ChatFilter.GROUPS -> chat.type == ChatType.GROUP.name || chat.type == ChatType.COMMUNITY.name
            }
            val matchSearch = searchQuery.isBlank() ||
                chat.name.contains(searchQuery, ignoreCase = true) ||
                chat.lastMessage.contains(searchQuery, ignoreCase = true)
            matchFilter && matchSearch
        }
    }
    val aiChat = remember(chats) { chats.firstOrNull { it.id == SakuraDatabase.AI_CHAT_ID } }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("chats_list"),
        contentPadding = PaddingValues(
            top = contentPadding.calculateTopPadding() + 4.dp,
            bottom = contentPadding.calculateBottomPadding() + 96.dp
        )
    ) {
        // Search Bar
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("Ask Sakura AI or search chats…") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "Search",
                        tint = MaterialTheme.colorScheme.primary
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(26.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = Color.Transparent
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .testTag("chat_search_input")
            )
        }

        // Filter Chips
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(ChatFilter.entries) { filter ->
                    val selected = selectedFilter == filter && !showArchived
                    FilterChip(
                        selected = selected,
                        onClick = {
                            if (showArchived) onToggleArchived()
                            onSelectFilter(filter)
                        },
                        label = {
                            Text(
                                text = filter.label,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        shape = RoundedCornerShape(20.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        modifier = Modifier.testTag("filter_chip_${filter.name.lowercase()}")
                    )
                }
            }
        }

        // Sakura AI Hero Card (Meta AI style)
        if (!showArchived && searchQuery.isBlank() && selectedFilter == ChatFilter.ALL) {
            item {
                AnimatedVisibility(visible = true, enter = fadeIn() + slideInVertically()) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .border(
                                width = 1.dp,
                                brush = Brush.horizontalGradient(extended.aiRingColors),
                                shape = RoundedCornerShape(24.dp)
                            )
                            .clickable { onOpenAi() }
                            .testTag("sakura_ai_banner"),
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SakuraAiRing(size = 50.dp, strokeWidth = 3.dp)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "Sakura AI",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer
                                    ) {
                                        Text(
                                            text = "Sample",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = aiChat?.lastMessage ?: "Ask anime recs, haikus & ideas 🌸",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = "Open Sakura AI",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }

        // Archived Chats Banner
        if (archivedChats.isNotEmpty() && searchQuery.isBlank() && selectedFilter == ChatFilter.ALL) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onToggleArchived() }
                        .padding(horizontal = 20.dp, vertical = 10.dp)
                        .testTag("archived_toggle"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (showArchived) Icons.Rounded.Unarchive else Icons.Rounded.Archive,
                        contentDescription = "Archived",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(14.dp))
                    Text(
                        text = if (showArchived) "Back to All Chats" else "Archived",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )
                    if (!showArchived) {
                        Text(
                            text = "${archivedChats.size}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Icon(
                        Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        if (visibleChats.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 56.dp, horizontal = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("🌸", fontSize = 42.sp)
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = if (searchQuery.isNotBlank()) "No matching chats found" else "No chats in this filter yet",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Tap the sakura compose button to start a new anime chat or group!",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(visibleChats, key = { it.id }) { chat ->
                ChatListRow(
                    chat = chat,
                    isTyping = chat.id in typingChatIds,
                    onClick = { onOpenChat(chat) },
                    onLongClick = { menuTarget = chat }
                )
            }
        }
    }

    // Long-press action sheet
    menuTarget?.let { target ->
        ModalBottomSheet(onDismissRequest = { menuTarget = null }) {
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AnimeAvatar(
                        emoji = target.avatarEmoji,
                        colorIndex = target.avatarColorIndex,
                        size = 44.dp
                    )
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(target.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(target.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Spacer(Modifier.height(12.dp))
                SheetActionRow(Icons.Rounded.PushPin, if (target.pinned) "Unpin chat" else "Pin to top") {
                    onTogglePin(target); menuTarget = null
                }
                SheetActionRow(Icons.AutoMirrored.Rounded.VolumeOff, if (target.muted) "Unmute notifications" else "Mute notifications") {
                    onToggleMute(target); menuTarget = null
                }
                SheetActionRow(
                    if (target.favorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    if (target.favorite) "Remove from favorites" else "Add to favorites"
                ) {
                    onToggleFavorite(target); menuTarget = null
                }
                SheetActionRow(Icons.Rounded.MarkChatUnread, if (target.unreadCount > 0) "Mark as read" else "Mark as unread") {
                    onToggleMarkUnread(target); menuTarget = null
                }
                SheetActionRow(if (target.archived) Icons.Rounded.Unarchive else Icons.Rounded.Archive, if (target.archived) "Unarchive chat" else "Archive chat") {
                    onToggleArchive(target); menuTarget = null
                }
                SheetActionRow(Icons.Rounded.DeleteOutline, "Delete chat", tint = extended.missedRed) {
                    onDeleteChat(target.id); menuTarget = null
                }
                Spacer(Modifier.height(18.dp))
            }
        }
    }

    if (showNewChatDialog) {
        NewChatDialog(
            onDismiss = onDismissNewChat,
            onCreate = { name, emoji, colorIdx, type ->
                onDismissNewChat()
                onCreateChat(name, emoji, colorIdx, type)
            }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ChatListRow(
    chat: ChatEntity,
    isTyping: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 3.dp)
            .clip(RoundedCornerShape(20.dp))
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .testTag("chat_row_${chat.id}"),
        color = if (chat.pinned) MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.7f)
        else Color.Transparent,
        shape = RoundedCornerShape(20.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AnimeAvatar(
                emoji = chat.avatarEmoji,
                colorIndex = chat.avatarColorIndex,
                size = 54.dp,
                isOnline = chat.online,
                isAi = chat.type == ChatType.AI.name
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = chat.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = formatChatTimestamp(chat.lastMessageTime),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (chat.unreadCount > 0) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(3.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isTyping) {
                        TypingDots(dotColor = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "typing…",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        if (chat.lastMessageOutgoing) {
                            ReadReceiptIcon(status = chat.lastMessageStatus, size = 15.dp)
                            Spacer(Modifier.width(4.dp))
                        }
                        Text(
                            text = chat.lastMessage.ifBlank { "No messages yet" },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(Modifier.width(6.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (chat.muted) {
                            Icon(
                                Icons.AutoMirrored.Rounded.VolumeOff,
                                contentDescription = "Muted",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        if (chat.pinned) {
                            Icon(
                                Icons.Rounded.PushPin,
                                contentDescription = "Pinned",
                                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.85f),
                                modifier = Modifier.size(15.dp)
                            )
                        }
                        if (chat.unreadCount > 0) {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary)
                                    .padding(horizontal = 7.dp, vertical = 2.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = chat.unreadCount.toString(),
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold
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
private fun SheetActionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color = MaterialTheme.colorScheme.onSurface,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(14.dp))
        Text(label, style = MaterialTheme.typography.bodyLarge, color = tint, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun NewChatDialog(
    onDismiss: () -> Unit,
    onCreate: (String, String, Int, ChatType) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var isGroup by remember { mutableStateOf(false) }
    val emojis = remember { listOf("🌸", "🦊", "⚡", "🌙", "🍡", "🎧", "🐉", "⛩️", "🔥", "🦋") }
    var selectedEmoji by remember { mutableStateOf(emojis.first()) }
    var selectedColor by remember { mutableIntStateOf(0) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.GroupAdd, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(8.dp))
                Text(if (isGroup) "New Anime Group" else "New Chat")
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = !isGroup,
                        onClick = { isGroup = false },
                        label = { Text("Direct Chat") }
                    )
                    FilterChip(
                        selected = isGroup,
                        onClick = { isGroup = true },
                        label = { Text("Group Chat") }
                    )
                }
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(if (isGroup) "Group name" else "Contact name") },
                    placeholder = { Text(if (isGroup) "e.g. Kyoto Night Club" else "e.g. Sora Takahashi") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Avatar Icon", style = MaterialTheme.typography.labelMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(emojis) { emoji ->
                        val active = emoji == selectedEmoji
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(
                                    if (active) MaterialTheme.colorScheme.primaryContainer
                                    else MaterialTheme.colorScheme.surfaceContainer
                                )
                                .clickable { selectedEmoji = emoji },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(emoji, fontSize = 22.sp)
                        }
                    }
                }
                Text("Accent Color", style = MaterialTheme.typography.labelMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(AvatarPalette.size) { idx ->
                        val active = idx == selectedColor
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(AvatarPalette[idx]))
                                .then(
                                    if (active) Modifier.border(3.dp, Color.White, CircleShape)
                                    else Modifier
                                )
                                .clickable { selectedColor = idx }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onCreate(
                        name,
                        selectedEmoji,
                        selectedColor,
                        if (isGroup) ChatType.GROUP else ChatType.DIRECT
                    )
                },
                enabled = name.trim().isNotEmpty()
            ) {
                Text("Create")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

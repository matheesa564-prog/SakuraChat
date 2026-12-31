package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Forward
import androidx.compose.material.icons.automirrored.rounded.Reply
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EmojiEmotions
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Poll
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.CallKind
import com.example.data.ChatEntity
import com.example.data.ChatType
import com.example.data.MessageEntity
import com.example.data.MessageType
import com.example.data.UserPrefs
import com.example.data.parsePollOptions
import com.example.ui.components.AnimeAvatar
import com.example.ui.components.AnimeWallpaperBackground
import com.example.ui.components.IosEmojiPickerPanel
import com.example.ui.components.QuickReactionBar
import com.example.ui.components.ReadReceiptIcon
import com.example.ui.components.TypingDots
import com.example.ui.components.formatDuration
import com.example.ui.components.formatMessageTime
import com.example.ui.theme.LocalSakuraColors
import com.example.ui.theme.SakuraPink

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatDetailScreen(
    chat: ChatEntity,
    allChats: List<ChatEntity>,
    messages: List<MessageEntity>,
    isTyping: Boolean,
    prefs: UserPrefs,
    onBack: () -> Unit,
    onSendMessage: (text: String, type: MessageType, mediaUri: String?, replyTo: MessageEntity?, voiceSec: Int, pollOptions: List<String>) -> Unit,
    onReact: (MessageEntity, String) -> Unit,
    onRecordEmoji: (String) -> Unit,
    onToggleStar: (MessageEntity) -> Unit,
    onDeleteMessage: (MessageEntity) -> Unit,
    onForwardMessage: (MessageEntity, String) -> Unit,
    onVotePoll: (MessageEntity, Int) -> Unit,
    onToggleMute: () -> Unit,
    onToggleDisappearing: () -> Unit,
    onClearChat: () -> Unit,
    onOpenWallpapers: () -> Unit,
    onStartCall: (CallKind) -> Unit,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    val extended = LocalSakuraColors.current
    val listState = rememberLazyListState()

    var input by remember { mutableStateOf("") }
    var showEmojiPicker by remember { mutableStateOf(false) }
    var showAttachSheet by remember { mutableStateOf(false) }
    var showPollDialog by remember { mutableStateOf(false) }
    var showMenu by remember { mutableStateOf(false) }
    var replyTarget by remember { mutableStateOf<MessageEntity?>(null) }
    var actionTarget by remember { mutableStateOf<MessageEntity?>(null) }
    var forwardTarget by remember { mutableStateOf<MessageEntity?>(null) }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            onSendMessage("Shared a photo ✨", MessageType.IMAGE, uri.toString(), replyTarget, 0, emptyList())
            replyTarget = null
        }
    }

    BackHandler {
        if (showEmojiPicker) showEmojiPicker = false else onBack()
    }

    LaunchedEffect(messages.size, isTyping) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem((messages.size - 1).coerceAtLeast(0))
        }
    }

    AnimeWallpaperBackground(
        wallpaperId = prefs.wallpaperId,
        dimAlpha = prefs.wallpaperDim,
        petalsEnabled = prefs.petalsEnabled,
        petalCount = 14
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
        ) {
            // Frosted Top Bar
            Surface(
                color = extended.glassSurface,
                tonalElevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 4.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("chat_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                    AnimeAvatar(
                        emoji = chat.avatarEmoji,
                        colorIndex = chat.avatarColorIndex,
                        size = 42.dp,
                        isOnline = chat.online,
                        isAi = chat.type == ChatType.AI.name
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = chat.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (isTyping) {
                                Text("typing…", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            } else {
                                Text(
                                    text = if (chat.disappearingEnabled) "⏱ 24h disappearing • ${chat.subtitle}" else chat.subtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                    IconButton(onClick = { onStartCall(CallKind.VIDEO) }) {
                        Icon(Icons.Rounded.Videocam, contentDescription = "Video call", tint = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(onClick = { onStartCall(CallKind.VOICE) }) {
                        Icon(Icons.Rounded.Call, contentDescription = "Voice call", tint = MaterialTheme.colorScheme.primary)
                    }
                    Box {
                        IconButton(onClick = { showMenu = true }) {
                            Icon(Icons.Rounded.MoreVert, contentDescription = "More options")
                        }
                        DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                            DropdownMenuItem(
                                text = { Text("Anime Wallpaper") },
                                leadingIcon = { Icon(Icons.Rounded.Wallpaper, contentDescription = null) },
                                onClick = { showMenu = false; onOpenWallpapers() }
                            )
                            DropdownMenuItem(
                                text = { Text(if (chat.muted) "Unmute chat" else "Mute chat") },
                                onClick = { showMenu = false; onToggleMute() }
                            )
                            DropdownMenuItem(
                                text = { Text(if (chat.disappearingEnabled) "Disappearing: ON" else "Disappearing: OFF") },
                                leadingIcon = { Icon(Icons.Rounded.Timer, contentDescription = null) },
                                onClick = { showMenu = false; onToggleDisappearing() }
                            )
                            DropdownMenuItem(
                                text = { Text("Clear messages") },
                                leadingIcon = { Icon(Icons.Rounded.DeleteOutline, contentDescription = null) },
                                onClick = { showMenu = false; onClearChat() }
                            )
                        }
                    }
                }
            }

            // Messages List
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .testTag("messages_list"),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(messages, key = { it.id }) { msg ->
                    MessageBubbleRow(
                        message = msg,
                        isGroup = chat.type == ChatType.GROUP.name,
                        onLongPress = { actionTarget = msg },
                        onVotePoll = { idx -> onVotePoll(msg, idx) }
                    )
                }
                if (isTyping) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = extended.bubbleIncoming,
                            modifier = Modifier.padding(top = 2.dp)
                        ) {
                            Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                                TypingDots(dotColor = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }

            // Reply preview bar
            AnimatedVisibility(visible = replyTarget != null) {
                replyTarget?.let { target ->
                    Surface(
                        color = extended.glassSurface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(4.dp)
                                    .height(34.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(SakuraPink)
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    target.senderName,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    target.text,
                                    style = MaterialTheme.typography.bodySmall,
                                    maxLines = 1
                                )
                            }
                            IconButton(onClick = { replyTarget = null }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Cancel reply")
                            }
                        }
                    }
                }
            }

            // Bottom Composer Bar
            Surface(
                color = extended.glassSurface,
                tonalElevation = 6.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(if (!showEmojiPicker) Modifier.navigationBarsPadding() else Modifier)
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    IconButton(
                        onClick = { showAttachSheet = true },
                        modifier = Modifier.testTag("attach_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Attach", tint = MaterialTheme.colorScheme.primary)
                    }
                    OutlinedTextField(
                        value = input,
                        onValueChange = { input = it },
                        placeholder = { Text("Message…") },
                        maxLines = 4,
                        shape = RoundedCornerShape(24.dp),
                        leadingIcon = {
                            IconButton(
                                onClick = { showEmojiPicker = !showEmojiPicker },
                                modifier = Modifier.testTag("emoji_toggle_button")
                            ) {
                                Icon(
                                    imageVector = if (showEmojiPicker) Icons.Rounded.Keyboard else Icons.Rounded.EmojiEmotions,
                                    contentDescription = "Emoji picker",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = Color.Transparent
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("message_input")
                    )
                    Spacer(Modifier.width(6.dp))
                    if (input.isNotBlank()) {
                        IconButton(
                            onClick = {
                                onSendMessage(input, MessageType.TEXT, null, replyTarget, 0, emptyList())
                                input = ""
                                replyTarget = null
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary)
                                .testTag("send_message_button")
                        ) {
                            Icon(
                                Icons.AutoMirrored.Rounded.Send,
                                contentDescription = "Send",
                                tint = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    } else {
                        IconButton(
                            onClick = {
                                onSendMessage("Voice note", MessageType.VOICE, null, replyTarget, 8, emptyList())
                                replyTarget = null
                                onNotify("Voice note sent 🎤")
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.secondaryContainer)
                                .testTag("voice_note_button")
                        ) {
                            Icon(
                                Icons.Rounded.Mic,
                                contentDescription = "Send voice note",
                                tint = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }
            }

            // iOS Emoji Picker Drawer
            AnimatedVisibility(
                visible = showEmojiPicker,
                enter = expandVertically(),
                exit = shrinkVertically()
            ) {
                IosEmojiPickerPanel(
                    recentEmojis = prefs.recentEmojis,
                    onEmojiSelected = { emoji ->
                        input += emoji
                        onRecordEmoji(emoji)
                    },
                    onBackspace = {
                        if (input.isNotEmpty()) {
                            val lastCodePoint = input.codePointBefore(input.length)
                            val charCount = Character.charCount(lastCodePoint)
                            input = input.dropLast(charCount)
                        }
                    },
                    modifier = Modifier.navigationBarsPadding()
                )
            }
        }
    }

    // Message long-press action sheet with iOS quick reactions
    actionTarget?.let { target ->
        ModalBottomSheet(onDismissRequest = { actionTarget = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                QuickReactionBar(
                    selectedReaction = target.reaction,
                    onReact = { emoji ->
                        onReact(target, emoji)
                        actionTarget = null
                    }
                )
                Spacer(Modifier.height(14.dp))
                SheetMenuItem(Icons.AutoMirrored.Rounded.Reply, "Reply") {
                    replyTarget = target; actionTarget = null
                }
                SheetMenuItem(Icons.Rounded.ContentCopy, "Copy text") {
                    val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    cb.setPrimaryClip(ClipData.newPlainText("SakuraChat", target.text))
                    onNotify("Copied to clipboard")
                    actionTarget = null
                }
                SheetMenuItem(
                    if (target.starred) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                    if (target.starred) "Unstar message" else "Star message"
                ) {
                    onToggleStar(target); actionTarget = null
                }
                SheetMenuItem(Icons.AutoMirrored.Rounded.Forward, "Forward") {
                    forwardTarget = target; actionTarget = null
                }
                SheetMenuItem(Icons.Rounded.DeleteOutline, "Delete message", extended.missedRed) {
                    onDeleteMessage(target); actionTarget = null
                }
                Spacer(Modifier.height(18.dp))
            }
        }
    }

    // Attach menu sheet
    if (showAttachSheet) {
        ModalBottomSheet(onDismissRequest = { showAttachSheet = false }) {
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
                Text("Send to ${chat.name}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    AttachTile(Icons.Rounded.Image, "Photo", SakuraPink) {
                        showAttachSheet = false
                        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    }
                    AttachTile(Icons.Rounded.Poll, "Poll", Color(0xFFB388FF)) {
                        showAttachSheet = false
                        showPollDialog = true
                    }
                    AttachTile(Icons.Rounded.LocationOn, "Location", Color(0xFF4ADE80)) {
                        showAttachSheet = false
                        onSendMessage("Shibuya Crossing, Tokyo 🗼", MessageType.LOCATION, null, replyTarget, 0, emptyList())
                        replyTarget = null
                    }
                    AttachTile(Icons.Rounded.AutoAwesome, "Sticker", Color(0xFFFFB86B)) {
                        showAttachSheet = false
                        onSendMessage("🌸✨🍡", MessageType.STICKER, null, replyTarget, 0, emptyList())
                        replyTarget = null
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }

    // Create poll dialog
    if (showPollDialog) {
        var question by remember { mutableStateOf("") }
        var opt1 by remember { mutableStateOf("") }
        var opt2 by remember { mutableStateOf("") }
        var opt3 by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showPollDialog = false },
            title = { Text("Create Poll 📊") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(question, { question = it }, label = { Text("Question") }, singleLine = true, shape = RoundedCornerShape(14.dp))
                    OutlinedTextField(opt1, { opt1 = it }, label = { Text("Option 1") }, singleLine = true, shape = RoundedCornerShape(14.dp))
                    OutlinedTextField(opt2, { opt2 = it }, label = { Text("Option 2") }, singleLine = true, shape = RoundedCornerShape(14.dp))
                    OutlinedTextField(opt3, { opt3 = it }, label = { Text("Option 3 (optional)") }, singleLine = true, shape = RoundedCornerShape(14.dp))
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val opts = listOf(opt1, opt2, opt3).map { it.trim() }.filter { it.isNotEmpty() }
                        onSendMessage(question, MessageType.POLL, null, null, 0, opts)
                        showPollDialog = false
                    },
                    enabled = question.isNotBlank() && opt1.isNotBlank() && opt2.isNotBlank()
                ) { Text("Send Poll") }
            },
            dismissButton = { TextButton(onClick = { showPollDialog = false }) { Text("Cancel") } }
        )
    }

    // Forward target picker
    forwardTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { forwardTarget = null },
            title = { Text("Forward to…") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    allChats.filter { it.id != chat.id }.take(6).forEach { dest ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    onForwardMessage(target, dest.id)
                                    forwardTarget = null
                                }
                                .padding(horizontal = 8.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AnimeAvatar(dest.avatarEmoji, dest.avatarColorIndex, size = 38.dp)
                            Spacer(Modifier.width(10.dp))
                            Text(dest.name, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { forwardTarget = null }) { Text("Cancel") } }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MessageBubbleRow(
    message: MessageEntity,
    isGroup: Boolean,
    onLongPress: () -> Unit,
    onVotePoll: (Int) -> Unit
) {
    val extended = LocalSakuraColors.current
    val isOut = message.isOutgoing
    val bubbleShape = RoundedCornerShape(
        topStart = 20.dp,
        topEnd = 20.dp,
        bottomStart = if (isOut) 20.dp else 6.dp,
        bottomEnd = if (isOut) 6.dp else 20.dp
    )

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (isOut) Alignment.End else Alignment.Start
    ) {
        if (message.type == MessageType.STICKER.name) {
            Text(
                text = message.text,
                fontSize = 48.sp,
                modifier = Modifier
                    .clip(RoundedCornerShape(18.dp))
                    .combinedClickable(onClick = {}, onLongClick = onLongPress)
                    .padding(4.dp)
            )
        } else {
            Surface(
                shape = bubbleShape,
                color = if (isOut) extended.bubbleOutgoing else extended.bubbleIncoming,
                tonalElevation = 2.dp,
                modifier = Modifier
                    .widthIn(max = 292.dp)
                    .clip(bubbleShape)
                    .combinedClickable(onClick = {}, onLongClick = onLongPress)
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                    if (isGroup && !isOut) {
                        Text(
                            text = message.senderName,
                            style = MaterialTheme.typography.labelMedium,
                            color = SakuraPink,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    if (!message.replyToText.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color.Black.copy(alpha = 0.16f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 6.dp)
                        ) {
                            Row(modifier = Modifier.padding(6.dp)) {
                                Box(
                                    modifier = Modifier
                                        .width(3.dp)
                                        .height(28.dp)
                                        .background(SakuraPink)
                                )
                                Spacer(Modifier.width(6.dp))
                                Column {
                                    Text(
                                        message.replyToSender ?: "Reply",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SakuraPink,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        message.replyToText,
                                        style = MaterialTheme.typography.bodySmall,
                                        maxLines = 1,
                                        color = (if (isOut) extended.bubbleOutgoingText else extended.bubbleIncomingText).copy(alpha = 0.8f)
                                    )
                                }
                            }
                        }
                    }

                    when (message.type) {
                        MessageType.IMAGE.name -> {
                            message.mediaUri?.let { uriStr ->
                                AsyncImage(
                                    model = Uri.parse(uriStr),
                                    contentDescription = "Photo message",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(190.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                )
                                Spacer(Modifier.height(6.dp))
                            }
                            if (message.text.isNotBlank()) {
                                Text(
                                    text = message.text,
                                    color = if (isOut) extended.bubbleOutgoingText else extended.bubbleIncomingText,
                                    style = MaterialTheme.typography.bodyLarge
                                )
                            }
                        }
                        MessageType.VOICE.name -> {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.width(205.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(SakuraPink),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = "Play voice note", tint = Color.White)
                                }
                                Spacer(Modifier.width(8.dp))
                                Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = SakuraPink, modifier = Modifier.weight(1f))
                                Text(
                                    text = formatDuration(message.voiceDurationSec.coerceAtLeast(1)),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isOut) extended.bubbleOutgoingText else extended.bubbleIncomingText
                                )
                            }
                        }
                        MessageType.POLL.name -> {
                            val opts = parsePollOptions(message.pollOptions)
                            val totalVotes = opts.sumOf { it.votes }.coerceAtLeast(1)
                            Text(
                                text = "📊 ${message.text}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isOut) extended.bubbleOutgoingText else extended.bubbleIncomingText
                            )
                            Spacer(Modifier.height(8.dp))
                            opts.forEachIndexed { idx, opt ->
                                val voted = message.pollVotedIndex == idx
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { onVotePoll(idx) }
                                        .padding(vertical = 4.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = (if (voted) "✓ " else "") + opt.label,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = if (voted) FontWeight.Bold else FontWeight.Normal,
                                            modifier = Modifier.weight(1f),
                                            color = if (isOut) extended.bubbleOutgoingText else extended.bubbleIncomingText
                                        )
                                        Text(
                                            text = "${opt.votes}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isOut) extended.bubbleOutgoingText else extended.bubbleIncomingText
                                        )
                                    }
                                    Spacer(Modifier.height(3.dp))
                                    LinearProgressIndicator(
                                        progress = { opt.votes.toFloat() / totalVotes.toFloat() },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(6.dp)
                                            .clip(RoundedCornerShape(4.dp)),
                                        color = if (voted) SakuraPink else MaterialTheme.colorScheme.secondary,
                                        trackColor = Color.White.copy(alpha = 0.16f)
                                    )
                                }
                            }
                        }
                        MessageType.LOCATION.name -> {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.LocationOn, contentDescription = "Location", tint = Color(0xFF4ADE80))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = message.text,
                                    color = if (isOut) extended.bubbleOutgoingText else extended.bubbleIncomingText,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                        else -> {
                            Text(
                                text = message.text,
                                color = if (isOut) extended.bubbleOutgoingText else extended.bubbleIncomingText,
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    }

                    Spacer(Modifier.height(3.dp))
                    Row(
                        modifier = Modifier.align(Alignment.End),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (message.starred) {
                            Icon(Icons.Rounded.Star, contentDescription = "Starred", tint = extended.goldStar, modifier = Modifier.size(13.dp))
                        }
                        Text(
                            text = formatMessageTime(message.timestamp),
                            style = MaterialTheme.typography.labelSmall,
                            color = (if (isOut) extended.bubbleOutgoingText else extended.bubbleIncomingText).copy(alpha = 0.72f)
                        )
                        if (isOut) {
                            ReadReceiptIcon(status = message.status, size = 14.dp)
                        }
                    }
                }
            }
        }

        // Reaction pill under bubble
        message.reaction?.let { emoji ->
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                shadowElevation = 3.dp,
                modifier = Modifier.padding(top = 2.dp, start = 8.dp, end = 8.dp)
            ) {
                Text(emoji, fontSize = 15.sp, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
            }
        }
    }
}

@Composable
private fun SheetMenuItem(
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
private fun AttachTile(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    color: Color,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(CircleShape)
                .background(color.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = label, tint = color, modifier = Modifier.size(26.dp))
        }
        Spacer(Modifier.height(6.dp))
        Text(label, style = MaterialTheme.typography.labelMedium)
    }
}

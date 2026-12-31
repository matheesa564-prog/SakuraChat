package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppWallpaper
import com.example.data.CallDirection
import com.example.data.CallKind
import com.example.data.CallLogEntity
import com.example.data.ChannelEntity
import com.example.data.ChatEntity
import com.example.data.ChatType
import com.example.data.LinkedDeviceEntity
import com.example.data.MessageEntity
import com.example.data.MessageStatus
import com.example.data.MessageType
import com.example.data.PollOption
import com.example.data.PreferencesManager
import com.example.data.SakuraDatabase
import com.example.data.SakuraRepository
import com.example.data.StatusEntity
import com.example.data.UserPrefs
import com.example.data.encodePollOptions
import com.example.data.parsePollOptions
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

enum class HomeTab { CHATS, UPDATES, COMMUNITIES, CALLS }
enum class ChatFilter(val label: String) { ALL("All"), UNREAD("Unread"), FAVORITES("Favorites"), GROUPS("Groups") }

data class ActiveCallSession(
    val contactName: String,
    val avatarEmoji: String,
    val avatarColorIndex: Int,
    val kind: CallKind
)

sealed interface AppScreen {
    data object Home : AppScreen
    data class ChatDetail(val chatId: String) : AppScreen
    data object SakuraAi : AppScreen
    data object LinkedDevices : AppScreen
    data object Settings : AppScreen
    data object Wallpapers : AppScreen
    data object StarredMessages : AppScreen
    data class StatusViewer(val statusId: Long) : AppScreen
}

class SakuraViewModel @JvmOverloads constructor(
    application: Application
) : AndroidViewModel(application) {

    private val repository = SakuraRepository(
        dao = SakuraDatabase.getInstance(application).sakuraDao(),
        preferences = PreferencesManager(application)
    )

    val prefs: StateFlow<UserPrefs> = repository.preferences.state

    val chats: StateFlow<List<ChatEntity>> = repository.chats
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val starredMessages: StateFlow<List<MessageEntity>> = repository.starredMessages
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val statuses: StateFlow<List<StatusEntity>> = repository.statuses
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val calls: StateFlow<List<CallLogEntity>> = repository.calls
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val linkedDevices: StateFlow<List<LinkedDeviceEntity>> = repository.linkedDevices
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val channels: StateFlow<List<ChannelEntity>> = repository.channels
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedTab = MutableStateFlow(HomeTab.CHATS)
    val selectedTab: StateFlow<HomeTab> = _selectedTab.asStateFlow()

    private val _chatFilter = MutableStateFlow(ChatFilter.ALL)
    val chatFilter: StateFlow<ChatFilter> = _chatFilter.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _showArchived = MutableStateFlow(false)
    val showArchived: StateFlow<Boolean> = _showArchived.asStateFlow()

    private val _backStack = MutableStateFlow<List<AppScreen>>(listOf(AppScreen.Home))
    val currentScreen: StateFlow<AppScreen> = MutableStateFlow<AppScreen>(AppScreen.Home).also { flow ->
        viewModelScope.launch {
            _backStack.collect { stack -> flow.value = stack.lastOrNull() ?: AppScreen.Home }
        }
    }

    private val _typingChatIds = MutableStateFlow<Set<String>>(emptySet())
    val typingChatIds: StateFlow<Set<String>> = _typingChatIds.asStateFlow()

    private val _activeCall = MutableStateFlow<ActiveCallSession?>(null)
    val activeCall: StateFlow<ActiveCallSession?> = _activeCall.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    val isAiPlaceholderMode: Boolean get() = repository.aiRepository.isUsingPlaceholder

    fun consumeSnackbar() {
        _snackbarMessage.value = null
    }

    fun showMessage(msg: String) {
        _snackbarMessage.value = msg
    }

    fun selectTab(tab: HomeTab) {
        _selectedTab.value = tab
    }

    fun selectFilter(filter: ChatFilter) {
        _chatFilter.value = filter
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun toggleShowArchived() {
        _showArchived.value = !_showArchived.value
    }

    fun navigateTo(screen: AppScreen) {
        val stack = _backStack.value
        if (stack.lastOrNull() == screen) return
        _backStack.value = stack + screen
        if (screen is AppScreen.ChatDetail) {
            markChatRead(screen.chatId)
        } else if (screen is AppScreen.SakuraAi) {
            markChatRead(SakuraDatabase.AI_CHAT_ID)
        } else if (screen is AppScreen.StatusViewer) {
            viewModelScope.launch { repository.markStatusViewed(screen.statusId) }
        }
    }

    fun navigateBack(): Boolean {
        val stack = _backStack.value
        return if (stack.size > 1) {
            _backStack.value = stack.dropLast(1)
            true
        } else {
            false
        }
    }

    fun observeMessages(chatId: String) = repository.observeMessages(chatId)
    fun observeChat(chatId: String) = repository.observeChat(chatId)

    fun markChatRead(chatId: String) {
        viewModelScope.launch {
            val chat = repository.getChatById(chatId) ?: return@launch
            if (chat.unreadCount > 0) {
                repository.updateChat(chat.copy(unreadCount = 0))
            }
        }
    }

    fun togglePin(chat: ChatEntity) {
        viewModelScope.launch {
            repository.updateChat(chat.copy(pinned = !chat.pinned))
            showMessage(if (!chat.pinned) "Pinned ${chat.name}" else "Unpinned ${chat.name}")
        }
    }

    fun toggleMute(chat: ChatEntity) {
        viewModelScope.launch {
            repository.updateChat(chat.copy(muted = !chat.muted))
            showMessage(if (!chat.muted) "Notifications muted" else "Notifications unmuted")
        }
    }

    fun toggleArchive(chat: ChatEntity) {
        viewModelScope.launch {
            repository.updateChat(chat.copy(archived = !chat.archived, pinned = if (!chat.archived) false else chat.pinned))
            showMessage(if (!chat.archived) "Archived ${chat.name}" else "Unarchived ${chat.name}")
        }
    }

    fun toggleFavorite(chat: ChatEntity) {
        viewModelScope.launch {
            repository.updateChat(chat.copy(favorite = !chat.favorite))
        }
    }

    fun toggleDisappearing(chat: ChatEntity) {
        viewModelScope.launch {
            val next = !chat.disappearingEnabled
            repository.updateChat(chat.copy(disappearingEnabled = next))
            showMessage(if (next) "Disappearing messages ON (24h)" else "Disappearing messages OFF")
        }
    }

    fun toggleMarkUnread(chat: ChatEntity) {
        viewModelScope.launch {
            repository.updateChat(chat.copy(unreadCount = if (chat.unreadCount > 0) 0 else 1))
        }
    }

    fun deleteChat(chatId: String) {
        viewModelScope.launch {
            repository.deleteChat(chatId)
            showMessage("Chat deleted")
        }
    }

    fun clearChat(chatId: String) {
        viewModelScope.launch {
            repository.clearChatMessages(chatId)
            val chat = repository.getChatById(chatId)
            if (chat != null) {
                repository.updateChat(chat.copy(lastMessage = "", unreadCount = 0))
            }
            showMessage("Chat history cleared")
        }
    }

    fun createChat(
        name: String,
        emoji: String,
        colorIndex: Int,
        type: ChatType,
        subtitle: String = "online",
        communityGroup: String = "",
        memberCount: Int = if (type == ChatType.GROUP) 3 else 2
    ) {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return
        val newId = "chat_${UUID.randomUUID().toString().take(8)}"
        val now = System.currentTimeMillis()
        viewModelScope.launch {
            val chat = ChatEntity(
                id = newId,
                name = cleanName,
                subtitle = subtitle,
                avatarEmoji = emoji,
                avatarColorIndex = colorIndex,
                type = type.name,
                lastMessage = if (type == ChatType.GROUP) "Group created — say konnichiwa! 🌸" else "New chat started ✨",
                lastMessageTime = now,
                online = true,
                disappearingEnabled = prefs.value.disappearingDefault,
                communityGroup = communityGroup,
                memberCount = memberCount
            )
            repository.upsertChat(chat)
            repository.insertMessage(
                MessageEntity(
                    chatId = newId,
                    senderName = cleanName,
                    isOutgoing = false,
                    text = if (type == ChatType.GROUP) "Welcome to $cleanName! Share anime wallpapers, polls, or voice notes 🎉" else "Hey! Happy to connect on SakuraChat 🌸",
                    timestamp = now
                )
            )
            navigateTo(AppScreen.ChatDetail(newId))
        }
    }

    fun sendMessage(
        chatId: String,
        text: String,
        type: MessageType = MessageType.TEXT,
        mediaUri: String? = null,
        replyTo: MessageEntity? = null,
        voiceDurationSec: Int = 0,
        pollOptions: List<String> = emptyList()
    ) {
        val trimmed = text.trim()
        if (type == MessageType.TEXT && trimmed.isEmpty()) return
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val encodedPoll = if (type == MessageType.POLL && pollOptions.isNotEmpty()) {
                encodePollOptions(pollOptions.map { PollOption(it, 0) })
            } else null

            val message = MessageEntity(
                chatId = chatId,
                senderName = prefs.value.displayName,
                isOutgoing = true,
                text = trimmed,
                type = type.name,
                mediaUri = mediaUri,
                timestamp = now,
                status = MessageStatus.SENT.name,
                replyToText = replyTo?.text?.take(90),
                replyToSender = replyTo?.senderName,
                voiceDurationSec = voiceDurationSec,
                pollOptions = encodedPoll
            )
            repository.insertMessage(message)

            val preview = when (type) {
                MessageType.IMAGE -> "📷 Photo" + if (trimmed.isNotEmpty()) " • $trimmed" else ""
                MessageType.VOICE -> "🎤 Voice message (0:${voiceDurationSec.toString().padStart(2, '0')})"
                MessageType.POLL -> "📊 Poll: $trimmed"
                MessageType.LOCATION -> "📍 Location: $trimmed"
                MessageType.STICKER -> trimmed
                MessageType.TEXT -> trimmed
            }

            val chat = repository.getChatById(chatId)
            if (chat != null) {
                repository.updateChat(
                    chat.copy(
                        lastMessage = preview,
                        lastMessageTime = now,
                        lastMessageOutgoing = true,
                        lastMessageStatus = MessageStatus.SENT.name,
                        unreadCount = 0
                    )
                )
            }

            // Simulate delivery & read receipts
            delay(450)
            repository.markOutgoingStatus(chatId, MessageStatus.DELIVERED.name)
            repository.getChatById(chatId)?.let {
                repository.updateChat(it.copy(lastMessageStatus = MessageStatus.DELIVERED.name))
            }

            if (chatId == SakuraDatabase.AI_CHAT_ID) {
                triggerAiReply(trimmed.ifEmpty { "Tell me something cool about anime!" })
            } else if (type != MessageType.POLL) {
                triggerAutoReply(chatId, preview)
            }
        }
    }

    private fun triggerAiReply(prompt: String) {
        viewModelScope.launch {
            _typingChatIds.value = _typingChatIds.value + SakuraDatabase.AI_CHAT_ID
            val replyText = repository.aiRepository.reply(prompt)
            val now = System.currentTimeMillis()
            repository.markOutgoingStatus(SakuraDatabase.AI_CHAT_ID, MessageStatus.READ.name)
            repository.insertMessage(
                MessageEntity(
                    chatId = SakuraDatabase.AI_CHAT_ID,
                    senderName = "Sakura AI",
                    isOutgoing = false,
                    text = replyText,
                    timestamp = now,
                    isAiSampleNotice = true
                )
            )
            repository.getChatById(SakuraDatabase.AI_CHAT_ID)?.let { chat ->
                repository.updateChat(
                    chat.copy(
                        lastMessage = replyText.lineSequence().firstOrNull { it.isNotBlank() } ?: replyText.take(60),
                        lastMessageTime = now,
                        lastMessageOutgoing = false,
                        lastMessageStatus = MessageStatus.READ.name
                    )
                )
            }
            _typingChatIds.value = _typingChatIds.value - SakuraDatabase.AI_CHAT_ID
        }
    }

    private fun triggerAutoReply(chatId: String, incomingPreview: String) {
        viewModelScope.launch {
            val chat = repository.getChatById(chatId) ?: return@launch
            delay(700)
            repository.markOutgoingStatus(chatId, MessageStatus.READ.name)
            repository.updateChat(chat.copy(lastMessageStatus = MessageStatus.READ.name))

            _typingChatIds.value = _typingChatIds.value + chatId
            delay(1300)
            val lower = incomingPreview.lowercase()
            val reply = when {
                "hi" in lower || "hey" in lower || "hello" in lower || "konnichiwa" in lower ->
                    "Konnichiwa! 🌸 Glad to hear from you!"
                "wallpaper" in lower || "theme" in lower ->
                    "The Tokyo Sunset & Sakura Shrine wallpapers look unreal together ✨"
                "voice" in lower ->
                    "Loved your voice note! Let's catch up properly tonight 🎧"
                "photo" in lower ->
                    "Such a clean shot! 🔥 Loving the vibe."
                "location" in lower ->
                    "On my way! Save me a seat near the window 🍜"
                else -> listOf(
                    "Haha love that! 🌸✨",
                    "Totally agree — count me in! 🙌",
                    "Wait that's actually so cool 😭🔥",
                    "Let's talk more on call later tonight! 📞"
                ).random()
            }
            val now = System.currentTimeMillis()
            val isOpen = (_backStack.value.lastOrNull() as? AppScreen.ChatDetail)?.chatId == chatId
            repository.insertMessage(
                MessageEntity(
                    chatId = chatId,
                    senderName = if (chat.type == ChatType.GROUP.name) "Yuki Tanaka" else chat.name,
                    isOutgoing = false,
                    text = reply,
                    timestamp = now
                )
            )
            repository.getChatById(chatId)?.let { latest ->
                repository.updateChat(
                    latest.copy(
                        lastMessage = reply,
                        lastMessageTime = now,
                        lastMessageOutgoing = false,
                        unreadCount = if (isOpen) 0 else latest.unreadCount + 1
                    )
                )
            }
            _typingChatIds.value = _typingChatIds.value - chatId
        }
    }

    fun reactToMessage(message: MessageEntity, emoji: String) {
        viewModelScope.launch {
            val next = if (message.reaction == emoji) null else emoji
            repository.setReaction(message.id, next)
            if (next != null) repository.preferences.recordEmoji(next)
        }
    }

    fun recordEmoji(emoji: String) {
        repository.preferences.recordEmoji(emoji)
    }

    fun toggleStar(message: MessageEntity) {
        viewModelScope.launch {
            repository.setStarred(message.id, !message.starred)
            showMessage(if (!message.starred) "Message starred ⭐" else "Removed from starred")
        }
    }

    fun deleteMessage(message: MessageEntity) {
        viewModelScope.launch {
            repository.deleteMessage(message.id)
            showMessage("Message deleted")
        }
    }

    fun forwardMessage(message: MessageEntity, targetChatId: String) {
        sendMessage(
            chatId = targetChatId,
            text = "↪ ${message.text}",
            type = MessageType.TEXT
        )
        showMessage("Message forwarded")
    }

    fun votePoll(message: MessageEntity, optionIndex: Int) {
        viewModelScope.launch {
            val currentOptions = parsePollOptions(message.pollOptions).toMutableList()
            if (optionIndex !in currentOptions.indices) return@launch
            if (message.pollVotedIndex == optionIndex) return@launch
            if (message.pollVotedIndex in currentOptions.indices) {
                val prev = currentOptions[message.pollVotedIndex]
                currentOptions[message.pollVotedIndex] = prev.copy(votes = (prev.votes - 1).coerceAtLeast(0))
            }
            val selected = currentOptions[optionIndex]
            currentOptions[optionIndex] = selected.copy(votes = selected.votes + 1)
            repository.updatePoll(message.id, encodePollOptions(currentOptions), optionIndex)
        }
    }

    // Statuses
    fun addStatus(caption: String, wallpaperId: String, mediaUri: String? = null) {
        viewModelScope.launch {
            repository.insertStatus(
                StatusEntity(
                    authorName = "My Status",
                    avatarEmoji = prefs.value.avatarEmoji,
                    avatarColorIndex = prefs.value.avatarColorIndex,
                    caption = caption.trim().ifEmpty { "Sakura vibes 🌸✨" },
                    wallpaperId = wallpaperId,
                    mediaUri = mediaUri,
                    timestamp = System.currentTimeMillis(),
                    viewed = false,
                    isMine = true,
                    likes = 0
                )
            )
            showMessage("Status posted! 🌸")
        }
    }

    fun likeStatus(statusId: Long) {
        viewModelScope.launch {
            repository.likeStatus(statusId)
        }
    }

    fun markStatusViewed(statusId: Long) {
        viewModelScope.launch {
            repository.markStatusViewed(statusId)
        }
    }

    // Channels
    fun toggleChannelFollow(channel: ChannelEntity) {
        viewModelScope.launch {
            repository.setChannelFollowed(channel.id, !channel.followed)
            showMessage(if (!channel.followed) "Following ${channel.name}" else "Unfollowed ${channel.name}")
        }
    }

    // Calls
    fun startCall(contactName: String, avatarEmoji: String, avatarColorIndex: Int, kind: CallKind) {
        _activeCall.value = ActiveCallSession(contactName, avatarEmoji, avatarColorIndex, kind)
    }

    fun endCall(durationSec: Int) {
        val session = _activeCall.value ?: return
        _activeCall.value = null
        viewModelScope.launch {
            repository.insertCall(
                CallLogEntity(
                    contactName = session.contactName,
                    avatarEmoji = session.avatarEmoji,
                    avatarColorIndex = session.avatarColorIndex,
                    kind = session.kind.name,
                    direction = CallDirection.OUTGOING.name,
                    timestamp = System.currentTimeMillis(),
                    durationSec = durationSec
                )
            )
        }
    }

    fun clearCallLog() {
        viewModelScope.launch {
            repository.clearCalls()
            showMessage("Call log cleared")
        }
    }

    // Linked Devices
    fun linkDevice(name: String, platform: String, browser: String) {
        viewModelScope.launch {
            repository.insertLinkedDevice(
                LinkedDeviceEntity(
                    deviceName = name.trim().ifEmpty { "Sakura Web Session" },
                    platform = platform,
                    browser = browser,
                    location = "Verified Device • E2EE",
                    lastActive = "Active now",
                    linkedAt = System.currentTimeMillis(),
                    active = true
                )
            )
            showMessage("Device linked successfully! 🔗")
        }
    }

    fun unlinkDevice(device: LinkedDeviceEntity) {
        viewModelScope.launch {
            repository.deleteLinkedDevice(device.id)
            showMessage("Logged out ${device.deviceName}")
        }
    }

    // Preferences
    fun updateProfile(name: String, about: String, emoji: String, colorIndex: Int) {
        repository.preferences.updateProfile(name, about, emoji, colorIndex)
        showMessage("Profile updated ✨")
    }

    fun setDarkTheme(enabled: Boolean) = repository.preferences.setDarkTheme(enabled)
    fun setIosRoundedFont(enabled: Boolean) = repository.preferences.setIosRoundedFont(enabled)
    fun setWallpaper(wallpaper: AppWallpaper) {
        repository.preferences.setWallpaper(wallpaper)
        showMessage("Wallpaper set to ${wallpaper.label}")
    }
    fun setWallpaperDim(dim: Float) = repository.preferences.setWallpaperDim(dim)
    fun setPetalsEnabled(enabled: Boolean) = repository.preferences.setPetalsEnabled(enabled)
    fun setReadReceipts(enabled: Boolean) = repository.preferences.setReadReceipts(enabled)
    fun setShowLastSeen(enabled: Boolean) = repository.preferences.setShowLastSeen(enabled)
    fun setDisappearingDefault(enabled: Boolean) = repository.preferences.setDisappearingDefault(enabled)
    fun setAppLockPreview(enabled: Boolean) = repository.preferences.setAppLockPreview(enabled)
}

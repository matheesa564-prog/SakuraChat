package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.ChatType
import com.example.data.SakuraDatabase
import com.example.ui.screens.ChatDetailScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LinkedDevicesScreen
import com.example.ui.screens.LiveCallOverlay
import com.example.ui.screens.SakuraAiScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StarredMessagesScreen
import com.example.ui.screens.StatusViewerScreen
import com.example.ui.screens.WallpapersScreen
import com.example.ui.theme.SakuraChatTheme
import com.example.viewmodel.AppScreen
import com.example.viewmodel.SakuraViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SakuraChatApp()
        }
    }
}

@Composable
fun SakuraChatApp(vm: SakuraViewModel = viewModel()) {
    val prefs by vm.prefs.collectAsStateWithLifecycle()
    val currentScreen by vm.currentScreen.collectAsStateWithLifecycle()
    val selectedTab by vm.selectedTab.collectAsStateWithLifecycle()
    val chats by vm.chats.collectAsStateWithLifecycle()
    val starredMessages by vm.starredMessages.collectAsStateWithLifecycle()
    val statuses by vm.statuses.collectAsStateWithLifecycle()
    val calls by vm.calls.collectAsStateWithLifecycle()
    val linkedDevices by vm.linkedDevices.collectAsStateWithLifecycle()
    val channels by vm.channels.collectAsStateWithLifecycle()
    val typingChatIds by vm.typingChatIds.collectAsStateWithLifecycle()
    val selectedFilter by vm.chatFilter.collectAsStateWithLifecycle()
    val searchQuery by vm.searchQuery.collectAsStateWithLifecycle()
    val showArchived by vm.showArchived.collectAsStateWithLifecycle()
    val activeCall by vm.activeCall.collectAsStateWithLifecycle()
    val snackbarMessage by vm.snackbarMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            vm.consumeSnackbar()
        }
    }

    SakuraChatTheme(
        darkTheme = prefs.darkTheme,
        useIosRoundedFont = prefs.useIosRoundedFont
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AnimatedContent(
                targetState = currentScreen,
                transitionSpec = {
                    if (targetState is AppScreen.Home) {
                        (fadeIn() + slideInHorizontally { -it / 6 }) togetherWith (fadeOut() + slideOutHorizontally { it / 6 })
                    } else {
                        (fadeIn() + slideInHorizontally { it / 5 }) togetherWith (fadeOut() + slideOutHorizontally { -it / 6 })
                    }
                },
                label = "screen_nav"
            ) { screen ->
                when (screen) {
                    is AppScreen.Home -> HomeScreen(
                        prefs = prefs,
                        selectedTab = selectedTab,
                        chats = chats,
                        statuses = statuses,
                        channels = channels,
                        calls = calls,
                        typingChatIds = typingChatIds,
                        selectedFilter = selectedFilter,
                        searchQuery = searchQuery,
                        showArchived = showArchived,
                        snackbarHostState = snackbarHostState,
                        onSelectTab = vm::selectTab,
                        onSelectFilter = vm::selectFilter,
                        onSearchChange = vm::setSearchQuery,
                        onToggleArchived = vm::toggleShowArchived,
                        onOpenChat = { chat ->
                            if (chat.id == SakuraDatabase.AI_CHAT_ID) vm.navigateTo(AppScreen.SakuraAi)
                            else vm.navigateTo(AppScreen.ChatDetail(chat.id))
                        },
                        onOpenAi = { vm.navigateTo(AppScreen.SakuraAi) },
                        onOpenLinkedDevices = { vm.navigateTo(AppScreen.LinkedDevices) },
                        onOpenWallpapers = { vm.navigateTo(AppScreen.Wallpapers) },
                        onOpenSettings = { vm.navigateTo(AppScreen.Settings) },
                        onOpenStarred = { vm.navigateTo(AppScreen.StarredMessages) },
                        onTogglePin = vm::togglePin,
                        onToggleMute = vm::toggleMute,
                        onToggleArchive = vm::toggleArchive,
                        onToggleFavorite = vm::toggleFavorite,
                        onToggleMarkUnread = vm::toggleMarkUnread,
                        onDeleteChat = vm::deleteChat,
                        onCreateChat = { name, emoji, colorIdx, type ->
                            vm.createChat(name, emoji, colorIdx, type)
                        },
                        onOpenStatus = { status -> vm.navigateTo(AppScreen.StatusViewer(status.id)) },
                        onAddStatus = vm::addStatus,
                        onToggleChannelFollow = vm::toggleChannelFollow,
                        onCreateCommunity = { name ->
                            vm.createChat(
                                name = "$name Announcements",
                                emoji = "📢",
                                colorIndex = 2,
                                type = ChatType.COMMUNITY,
                                subtitle = "Community Announcements",
                                communityGroup = name.trim(),
                                memberCount = 12
                            )
                        },
                        onStartCall = vm::startCall,
                        onClearCalls = vm::clearCallLog
                    )

                    is AppScreen.ChatDetail -> {
                        val chat by vm.observeChat(screen.chatId).collectAsStateWithLifecycle(initialValue = chats.firstOrNull { it.id == screen.chatId })
                        val messages by vm.observeMessages(screen.chatId).collectAsStateWithLifecycle(initialValue = emptyList())
                        chat?.let { currentChat ->
                            ChatDetailScreen(
                                chat = currentChat,
                                allChats = chats,
                                messages = messages,
                                isTyping = currentChat.id in typingChatIds,
                                prefs = prefs,
                                onBack = { vm.navigateBack() },
                                onSendMessage = { text, type, uri, reply, voiceSec, pollOpts ->
                                    vm.sendMessage(currentChat.id, text, type, uri, reply, voiceSec, pollOpts)
                                },
                                onReact = vm::reactToMessage,
                                onRecordEmoji = vm::recordEmoji,
                                onToggleStar = vm::toggleStar,
                                onDeleteMessage = vm::deleteMessage,
                                onForwardMessage = vm::forwardMessage,
                                onVotePoll = vm::votePoll,
                                onToggleMute = { vm.toggleMute(currentChat) },
                                onToggleDisappearing = { vm.toggleDisappearing(currentChat) },
                                onClearChat = { vm.clearChat(currentChat.id) },
                                onOpenWallpapers = { vm.navigateTo(AppScreen.Wallpapers) },
                                onStartCall = { kind ->
                                    vm.startCall(currentChat.name, currentChat.avatarEmoji, currentChat.avatarColorIndex, kind)
                                },
                                onNotify = vm::showMessage
                            )
                        }
                    }

                    is AppScreen.SakuraAi -> {
                        val aiMessages by vm.observeMessages(SakuraDatabase.AI_CHAT_ID)
                            .collectAsStateWithLifecycle(initialValue = emptyList())
                        SakuraAiScreen(
                            messages = aiMessages,
                            isThinking = SakuraDatabase.AI_CHAT_ID in typingChatIds,
                            isPlaceholderMode = vm.isAiPlaceholderMode,
                            onBack = { vm.navigateBack() },
                            onSendPrompt = { prompt -> vm.sendMessage(SakuraDatabase.AI_CHAT_ID, prompt) },
                            onClearHistory = { vm.clearChat(SakuraDatabase.AI_CHAT_ID) }
                        )
                    }

                    is AppScreen.LinkedDevices -> LinkedDevicesScreen(
                        devices = linkedDevices,
                        onBack = { vm.navigateBack() },
                        onLinkDevice = vm::linkDevice,
                        onUnlinkDevice = vm::unlinkDevice
                    )

                    is AppScreen.Settings -> SettingsScreen(
                        prefs = prefs,
                        linkedCount = linkedDevices.size,
                        starredCount = starredMessages.size,
                        onBack = { vm.navigateBack() },
                        onUpdateProfile = vm::updateProfile,
                        onOpenLinkedDevices = { vm.navigateTo(AppScreen.LinkedDevices) },
                        onOpenWallpapers = { vm.navigateTo(AppScreen.Wallpapers) },
                        onOpenStarred = { vm.navigateTo(AppScreen.StarredMessages) },
                        onToggleDarkTheme = vm::setDarkTheme,
                        onToggleRoundedFont = vm::setIosRoundedFont,
                        onTogglePetals = vm::setPetalsEnabled,
                        onToggleReadReceipts = vm::setReadReceipts,
                        onToggleLastSeen = vm::setShowLastSeen,
                        onToggleDisappearing = vm::setDisappearingDefault,
                        onToggleAppLock = vm::setAppLockPreview
                    )

                    is AppScreen.Wallpapers -> WallpapersScreen(
                        prefs = prefs,
                        onBack = { vm.navigateBack() },
                        onSelectWallpaper = vm::setWallpaper,
                        onChangeDim = vm::setWallpaperDim,
                        onTogglePetals = vm::setPetalsEnabled
                    )

                    is AppScreen.StarredMessages -> StarredMessagesScreen(
                        messages = starredMessages,
                        onBack = { vm.navigateBack() },
                        onUnstar = vm::toggleStar
                    )

                    is AppScreen.StatusViewer -> {
                        val status = statuses.firstOrNull { it.id == screen.statusId }
                        if (status != null) {
                            StatusViewerScreen(
                                status = status,
                                onLike = { vm.likeStatus(status.id) },
                                onClose = { vm.navigateBack() }
                            )
                        }
                    }
                }
            }

            // Full-screen animated Call Overlay
            activeCall?.let { session ->
                LiveCallOverlay(
                    session = session,
                    onEndCall = { duration -> vm.endCall(duration) }
                )
            }
        }
    }
}

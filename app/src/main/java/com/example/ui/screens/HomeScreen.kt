package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.rounded.AddComment
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CallKind
import com.example.data.ChannelEntity
import com.example.data.ChatEntity
import com.example.data.ChatType
import com.example.data.StatusEntity
import com.example.data.UserPrefs
import com.example.ui.components.FloatingSakuraPetals
import com.example.ui.components.SakuraAiRing
import com.example.ui.theme.LocalSakuraColors
import com.example.ui.theme.SakuraPink
import com.example.viewmodel.ChatFilter
import com.example.viewmodel.HomeTab

@Composable
fun HomeScreen(
    prefs: UserPrefs,
    selectedTab: HomeTab,
    chats: List<ChatEntity>,
    statuses: List<StatusEntity>,
    channels: List<ChannelEntity>,
    calls: List<com.example.data.CallLogEntity>,
    typingChatIds: Set<String>,
    selectedFilter: ChatFilter,
    searchQuery: String,
    showArchived: Boolean,
    snackbarHostState: SnackbarHostState,
    onSelectTab: (HomeTab) -> Unit,
    onSelectFilter: (ChatFilter) -> Unit,
    onSearchChange: (String) -> Unit,
    onToggleArchived: () -> Unit,
    onOpenChat: (ChatEntity) -> Unit,
    onOpenAi: () -> Unit,
    onOpenLinkedDevices: () -> Unit,
    onOpenWallpapers: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenStarred: () -> Unit,
    onTogglePin: (ChatEntity) -> Unit,
    onToggleMute: (ChatEntity) -> Unit,
    onToggleArchive: (ChatEntity) -> Unit,
    onToggleFavorite: (ChatEntity) -> Unit,
    onToggleMarkUnread: (ChatEntity) -> Unit,
    onDeleteChat: (String) -> Unit,
    onCreateChat: (name: String, emoji: String, colorIdx: Int, type: ChatType) -> Unit,
    onOpenStatus: (StatusEntity) -> Unit,
    onAddStatus: (caption: String, wallpaperId: String, mediaUri: String?) -> Unit,
    onToggleChannelFollow: (ChannelEntity) -> Unit,
    onCreateCommunity: (String) -> Unit,
    onStartCall: (name: String, emoji: String, colorIdx: Int, kind: CallKind) -> Unit,
    onClearCalls: () -> Unit
) {
    val extended = LocalSakuraColors.current
    var showOverflow by remember { mutableStateOf(false) }
    var showNewChat by remember { mutableStateOf(false) }
    val totalUnread = remember(chats) { chats.filter { !it.archived }.sumOf { it.unreadCount } }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 680.dp

        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            containerColor = MaterialTheme.colorScheme.background,
            floatingActionButton = {
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(bottom = if (useRail) 8.dp else 72.dp)
                ) {
                    // Iridescent Sakura AI Ring Button (like Meta AI FAB)
                    Surface(
                        shape = CircleShape,
                        shadowElevation = 10.dp,
                        color = extended.glassSurface,
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .clickable { onOpenAi() }
                            .testTag("fab_sakura_ai")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            SakuraAiRing(size = 44.dp, strokeWidth = 3.dp, showOrbImage = true)
                        }
                    }

                    if (selectedTab == HomeTab.CHATS) {
                        FloatingActionButton(
                            onClick = { showNewChat = true },
                            shape = RoundedCornerShape(18.dp),
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.testTag("fab_new_chat")
                        ) {
                            Icon(Icons.Rounded.AddComment, contentDescription = "New Chat")
                        }
                    }
                }
            }
        ) { innerPadding ->
            Box(modifier = Modifier.fillMaxSize()) {
                if (prefs.petalsEnabled) {
                    FloatingSakuraPetals(petalCount = 10)
                }
                Row(modifier = Modifier.fillMaxSize()) {
                    if (useRail) {
                        NavigationRail(
                            modifier = Modifier
                                .fillMaxHeight()
                                .statusBarsPadding(),
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                        ) {
                            Spacer(Modifier.height(12.dp))
                            HomeTab.entries.forEach { tab ->
                                val selected = tab == selectedTab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { onSelectTab(tab) },
                                    icon = { TabIcon(tab, selected, totalUnread) },
                                    label = { Text(tabLabel(tab)) }
                                )
                            }
                        }
                    }

                    Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                        // Top App Bar
                        Surface(
                            color = extended.glassSurface,
                            tonalElevation = 2.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .statusBarsPadding()
                                    .padding(start = 18.dp, end = 6.dp, top = 8.dp, bottom = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = when (selectedTab) {
                                        HomeTab.CHATS -> "SakuraChat"
                                        HomeTab.UPDATES -> "Updates"
                                        HomeTab.COMMUNITIES -> "Communities"
                                        HomeTab.CALLS -> "Calls"
                                    },
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        brush = if (selectedTab == HomeTab.CHATS) extended.sakuraGradient else null
                                    ),
                                    color = if (selectedTab == HomeTab.CHATS) Color.Unspecified else MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = onOpenWallpapers,
                                    modifier = Modifier.testTag("top_wallpapers_button")
                                ) {
                                    Icon(
                                        Icons.Rounded.Wallpaper,
                                        contentDescription = "Anime Wallpapers",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                                IconButton(
                                    onClick = onOpenLinkedDevices,
                                    modifier = Modifier.testTag("top_linked_devices_button")
                                ) {
                                    Icon(
                                        Icons.Rounded.Devices,
                                        contentDescription = "Linked Devices",
                                        tint = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Box {
                                    IconButton(
                                        onClick = { showOverflow = true },
                                        modifier = Modifier.testTag("top_overflow_button")
                                    ) {
                                        Icon(Icons.Rounded.MoreVert, contentDescription = "Menu")
                                    }
                                    DropdownMenu(
                                        expanded = showOverflow,
                                        onDismissRequest = { showOverflow = false }
                                    ) {
                                        DropdownMenuItem(
                                            text = { Text("New group") },
                                            onClick = { showOverflow = false; showNewChat = true }
                                        )
                                        DropdownMenuItem(
                                            text = { Text("Linked devices") },
                                            leadingIcon = { Icon(Icons.Rounded.Devices, contentDescription = null) },
                                            onClick = { showOverflow = false; onOpenLinkedDevices() }
                                        )
                                        DropdownMenuItem(
                                            text = { Text("Starred messages") },
                                            leadingIcon = { Icon(Icons.Rounded.Star, contentDescription = null) },
                                            onClick = { showOverflow = false; onOpenStarred() }
                                        )
                                        DropdownMenuItem(
                                            text = { Text("Anime wallpapers") },
                                            leadingIcon = { Icon(Icons.Rounded.Wallpaper, contentDescription = null) },
                                            onClick = { showOverflow = false; onOpenWallpapers() }
                                        )
                                        DropdownMenuItem(
                                            text = { Text("Settings") },
                                            leadingIcon = { Icon(Icons.Rounded.Settings, contentDescription = null) },
                                            onClick = { showOverflow = false; onOpenSettings() }
                                        )
                                    }
                                }
                            }
                        }

                        // Tab Body
                        Box(modifier = Modifier.weight(1f)) {
                            AnimatedContent(
                                targetState = selectedTab,
                                transitionSpec = { fadeIn() togetherWith fadeOut() },
                                label = "tab_content"
                            ) { tab ->
                                when (tab) {
                                    HomeTab.CHATS -> ChatsTab(
                                        chats = chats,
                                        typingChatIds = typingChatIds,
                                        selectedFilter = selectedFilter,
                                        searchQuery = searchQuery,
                                        showArchived = showArchived,
                                        onSelectFilter = onSelectFilter,
                                        onSearchChange = onSearchChange,
                                        onToggleArchived = onToggleArchived,
                                        onOpenChat = onOpenChat,
                                        onOpenAi = onOpenAi,
                                        onTogglePin = onTogglePin,
                                        onToggleMute = onToggleMute,
                                        onToggleArchive = onToggleArchive,
                                        onToggleFavorite = onToggleFavorite,
                                        onToggleMarkUnread = onToggleMarkUnread,
                                        onDeleteChat = onDeleteChat,
                                        showNewChatDialog = showNewChat,
                                        onDismissNewChat = { showNewChat = false },
                                        onCreateChat = onCreateChat,
                                        contentPadding = innerPadding
                                    )
                                    HomeTab.UPDATES -> UpdatesTab(
                                        prefs = prefs,
                                        statuses = statuses,
                                        channels = channels,
                                        onOpenStatus = onOpenStatus,
                                        onAddStatus = onAddStatus,
                                        onToggleChannelFollow = onToggleChannelFollow,
                                        contentPadding = innerPadding
                                    )
                                    HomeTab.COMMUNITIES -> CommunitiesTab(
                                        chats = chats,
                                        onOpenChat = onOpenChat,
                                        onCreateCommunity = onCreateCommunity,
                                        contentPadding = innerPadding
                                    )
                                    HomeTab.CALLS -> CallsTab(
                                        calls = calls,
                                        onStartCall = onStartCall,
                                        onClearCalls = onClearCalls,
                                        contentPadding = innerPadding
                                    )
                                }
                            }
                        }
                    }
                }

                // Floating iOS-style Glass Pill Navigation Bar (Compact/Medium)
                if (!useRail) {
                    Surface(
                        shape = RoundedCornerShape(32.dp),
                        color = extended.glassSurface,
                        tonalElevation = 10.dp,
                        shadowElevation = 14.dp,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                            .fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            HomeTab.entries.forEach { tab ->
                                val selected = tab == selectedTab
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(24.dp))
                                        .background(
                                            if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f)
                                            else Color.Transparent
                                        )
                                        .clickable { onSelectTab(tab) }
                                        .padding(vertical = 8.dp)
                                        .testTag("nav_tab_${tab.name.lowercase()}")
                                ) {
                                    TabIcon(tab, selected, totalUnread)
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = tabLabel(tab),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (selected) SakuraPink else MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TabIcon(tab: HomeTab, selected: Boolean, unreadChats: Int) {
    val tint = if (selected) SakuraPink else MaterialTheme.colorScheme.onSurfaceVariant
    when (tab) {
        HomeTab.CHATS -> BadgedBox(
            badge = {
                if (unreadChats > 0) {
                    Badge(containerColor = SakuraPink, contentColor = Color.White) {
                        Text(unreadChats.coerceAtMost(99).toString())
                    }
                }
            }
        ) {
            Icon(
                imageVector = if (selected) Icons.Filled.ChatBubble else Icons.Outlined.ChatBubbleOutline,
                contentDescription = "Chats",
                tint = tint,
                modifier = Modifier.size(22.dp)
            )
        }
        HomeTab.UPDATES -> Icon(
            imageVector = Icons.Rounded.AutoAwesome,
            contentDescription = "Updates",
            tint = tint,
            modifier = Modifier.size(22.dp)
        )
        HomeTab.COMMUNITIES -> Icon(
            imageVector = if (selected) Icons.Filled.Groups else Icons.Outlined.Groups,
            contentDescription = "Communities",
            tint = tint,
            modifier = Modifier.size(23.dp)
        )
        HomeTab.CALLS -> Icon(
            imageVector = if (selected) Icons.Filled.Call else Icons.Outlined.Call,
            contentDescription = "Calls",
            tint = tint,
            modifier = Modifier.size(22.dp)
        )
    }
}

private fun tabLabel(tab: HomeTab): String = when (tab) {
    HomeTab.CHATS -> "Chats"
    HomeTab.UPDATES -> "Updates"
    HomeTab.COMMUNITIES -> "Clubs"
    HomeTab.CALLS -> "Calls"
}

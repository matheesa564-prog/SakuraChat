package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalSakuraColors

data class EmojiCategory(val icon: String, val label: String, val emojis: List<String>)

val QUICK_REACTIONS = listOf("❤️", "😂", "😮", "😢", "🙏", "🔥", "🌸")

val IOS_EMOJI_CATEGORIES = listOf(
    EmojiCategory(
        icon = "😀",
        label = "Smileys",
        emojis = listOf(
            "😀", "😃", "😄", "😁", "😆", "😅", "🤣", "😂", "🙂", "🙃", "😉", "😊",
            "😇", "🥰", "😍", "🤩", "😘", "😗", "😚", "😋", "😛", "😜", "🤪", "😝",
            "🤗", "🤭", "🤫", "🤔", "🫡", "😐", "😏", "😌", "😔", "😪", "😴", "😭",
            "😤", "😠", "🤯", "😳", "🥺", "🥹", "😱", "😨", "😎", "🤓", "🧐", "🥳"
        )
    ),
    EmojiCategory(
        icon = "🌸",
        label = "Anime",
        emojis = listOf(
            "🌸", "🌺", "🌙", "⭐", "🌟", "✨", "💫", "⚡", "🔥", "🌈", "☔", "🌊",
            "⛩️", "🗼", "🗾", "🏮", "🎎", "🎏", "🎐", "🎋", "🎑", "🥷", "⚔️", "🛡️",
            "🦊", "🐱", "🐼", "🐰", "🐉", "🦋", "🦢", "🍃", "🍂", "❄️", "☁️", "🌅"
        )
    ),
    EmojiCategory(
        icon = "❤️",
        label = "Hearts",
        emojis = listOf(
            "❤️", "🩷", "🧡", "💛", "💚", "🩵", "💙", "💜", "🖤", "🤍", "🤎", "💔",
            "❤️‍🔥", "💖", "💗", "💓", "💞", "💕", "💟", "❣️", "💌", "💋", "🫶", "🤝",
            "👍", "👎", "👏", "🙌", "🙏", "✌️", "🤞", "🤟", "🤘", "👌", "🤌", "💪"
        )
    ),
    EmojiCategory(
        icon = "🍜",
        label = "Food",
        emojis = listOf(
            "🍜", "🍣", "🍱", "🍙", "🍘", "🍡", "🍢", "🥟", "🍤", "🍥", "🍵", "🧋",
            "☕", "🥤", "🍰", "🧁", "🍓", "🍑", "🍒", "🍉", "🍕", "🍔", "🍟", "🍿",
            "🍩", "🍪", "🍫", "🍦", "🍧", "🍨", "🍯", "🥐", "🥞", "🥗", "🍛", "🍲"
        )
    ),
    EmojiCategory(
        icon = "🎧",
        label = "Vibes",
        emojis = listOf(
            "🎧", "🎵", "🎶", "🎸", "🎹", "🎤", "🎬", "📷", "📸", "🎨", "🖌️", "🎮",
            "🕹️", "📱", "💻", "⌚", "💡", "🔮", "💎", "👑", "🎀", "🧸", "🎁", "🎉",
            "🎊", "🎈", "🚀", "✈️", "🚲", "📍", "⏰", "📚", "✏️", "💌", "🔒", "💯"
        )
    )
)

@Composable
fun QuickReactionBar(
    selectedReaction: String?,
    onReact: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val extended = LocalSakuraColors.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(28.dp),
        color = extended.glassSurface,
        tonalElevation = 8.dp,
        shadowElevation = 10.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            QUICK_REACTIONS.forEach { emoji ->
                val isSelected = selectedReaction == emoji
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(
                            if (isSelected) MaterialTheme.colorScheme.primaryContainer
                            else androidx.compose.ui.graphics.Color.Transparent
                        )
                        .clickable { onReact(emoji) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = emoji, fontSize = if (isSelected) 24.sp else 21.sp)
                }
            }
        }
    }
}

@Composable
fun IosEmojiPickerPanel(
    recentEmojis: List<String>,
    onEmojiSelected: (String) -> Unit,
    onBackspace: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedCategory by remember { mutableIntStateOf(0) }
    var search by remember { mutableStateOf("") }
    val allEmojis = remember { IOS_EMOJI_CATEGORIES.flatMap { it.emojis }.distinct() }
    val visibleEmojis = remember(selectedCategory, search, recentEmojis) {
        if (search.isNotBlank()) {
            val matchCat = IOS_EMOJI_CATEGORIES.filter {
                it.label.contains(search.trim(), ignoreCase = true)
            }.flatMap { it.emojis }
            matchCat.ifEmpty { allEmojis }
        } else {
            IOS_EMOJI_CATEGORIES[selectedCategory].emojis
        }
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(310.dp)
            .testTag("ios_emoji_picker"),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        tonalElevation = 6.dp
    ) {
        Column(modifier = Modifier.padding(top = 10.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = { Text("Search emoji style...", fontSize = 13.sp) },
                    leadingIcon = {
                        Icon(
                            Icons.Rounded.Search,
                            contentDescription = "Search emojis",
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(20.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                )
                Spacer(Modifier.width(4.dp))
                IconButton(
                    onClick = onBackspace,
                    modifier = Modifier.testTag("emoji_backspace_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Backspace,
                        contentDescription = "Delete character",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Recent row
            if (recentEmojis.isNotEmpty() && search.isBlank()) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    items(recentEmojis) { emoji ->
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable { onEmojiSelected(emoji) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = emoji, fontSize = 24.sp)
                        }
                    }
                }
            }

            // Grid
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 48.dp),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
            ) {
                items(visibleEmojis) { emoji ->
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onEmojiSelected(emoji) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = emoji, fontSize = 26.sp)
                    }
                }
            }

            // Category Pill Tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceContainer)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                IOS_EMOJI_CATEGORIES.forEachIndexed { idx, cat ->
                    val active = idx == selectedCategory && search.isBlank()
                    Box(
                        modifier = Modifier
                            .height(48.dp)
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                if (active) MaterialTheme.colorScheme.primaryContainer
                                else androidx.compose.ui.graphics.Color.Transparent
                            )
                            .clickable {
                                search = ""
                                selectedCategory = idx
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = cat.icon,
                            fontSize = if (active) 22.sp else 19.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

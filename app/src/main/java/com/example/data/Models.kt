package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.R

enum class ChatType { DIRECT, GROUP, AI, COMMUNITY }
enum class MessageType { TEXT, IMAGE, VOICE, POLL, LOCATION, STICKER }
enum class MessageStatus { SENT, DELIVERED, READ }
enum class CallDirection { INCOMING, OUTGOING, MISSED }
enum class CallKind { VOICE, VIDEO }

enum class AppWallpaper(
    val id: String,
    val label: String,
    val subtitle: String,
    val drawableRes: Int? = null
) {
    SAKURA_NIGHT(
        id = "sakura_night",
        label = "Sakura Shrine",
        subtitle = "Moonlit Kyoto lanterns",
        drawableRes = R.drawable.img_wallpaper_sakura_night
    ),
    TOKYO_SUNSET(
        id = "tokyo_sunset",
        label = "Tokyo Sunset",
        subtitle = "Twilight clouds & stars",
        drawableRes = R.drawable.img_wallpaper_tokyo_sunset
    ),
    MYSTIC_FOREST(
        id = "mystic_forest",
        label = "Spirit Forest",
        subtitle = "Glowing cyan fireflies",
        drawableRes = R.drawable.img_wallpaper_mystic_forest
    ),
    GRADIENT_VELVET(
        id = "gradient_velvet",
        label = "Sakura Velvet",
        subtitle = "Minimal gradient aurora",
        drawableRes = null
    ),
    CLEAN_DARK(
        id = "clean_dark",
        label = "Midnight Zen",
        subtitle = "Pure distraction-free",
        drawableRes = null
    );

    companion object {
        fun fromId(id: String): AppWallpaper = entries.firstOrNull { it.id == id } ?: SAKURA_NIGHT
    }
}

@Entity(tableName = "chats")
data class ChatEntity(
    @PrimaryKey val id: String,
    val name: String,
    val subtitle: String,
    val avatarEmoji: String,
    val avatarColorIndex: Int,
    val type: String = ChatType.DIRECT.name,
    val lastMessage: String = "",
    val lastMessageTime: Long = System.currentTimeMillis(),
    val lastMessageOutgoing: Boolean = false,
    val lastMessageStatus: String = MessageStatus.READ.name,
    val unreadCount: Int = 0,
    val pinned: Boolean = false,
    val muted: Boolean = false,
    val archived: Boolean = false,
    val favorite: Boolean = false,
    val online: Boolean = false,
    val disappearingEnabled: Boolean = false,
    val communityGroup: String = "",
    val memberCount: Int = 2,
    val draft: String = ""
)

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val chatId: String,
    val senderName: String,
    val isOutgoing: Boolean,
    val text: String,
    val type: String = MessageType.TEXT.name,
    val mediaUri: String? = null,
    val timestamp: Long = System.currentTimeMillis(),
    val status: String = MessageStatus.READ.name,
    val replyToText: String? = null,
    val replyToSender: String? = null,
    val reaction: String? = null,
    val starred: Boolean = false,
    val voiceDurationSec: Int = 0,
    val pollOptions: String? = null, // pipe-separated "Option A::2|Option B::1"
    val pollVotedIndex: Int = -1,
    val isAiSampleNotice: Boolean = false
)

@Entity(tableName = "statuses")
data class StatusEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val authorName: String,
    val avatarEmoji: String,
    val avatarColorIndex: Int,
    val caption: String,
    val wallpaperId: String = AppWallpaper.SAKURA_NIGHT.id,
    val mediaUri: String? = null,
    val timestamp: Long = System.currentTimeMillis(),
    val viewed: Boolean = false,
    val isMine: Boolean = false,
    val likes: Int = 0
)

@Entity(tableName = "call_logs")
data class CallLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val contactName: String,
    val avatarEmoji: String,
    val avatarColorIndex: Int,
    val kind: String = CallKind.VOICE.name,
    val direction: String = CallDirection.INCOMING.name,
    val timestamp: Long = System.currentTimeMillis(),
    val durationSec: Int = 0
)

@Entity(tableName = "linked_devices")
data class LinkedDeviceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val deviceName: String,
    val platform: String, // "MacBook", "Windows", "iPad", "Linux", "Web"
    val browser: String,
    val location: String,
    val lastActive: String,
    val linkedAt: Long = System.currentTimeMillis(),
    val active: Boolean = true
)

@Entity(tableName = "channels")
data class ChannelEntity(
    @PrimaryKey val id: String,
    val name: String,
    val description: String,
    val avatarEmoji: String,
    val avatarColorIndex: Int,
    val followersCount: String,
    val latestUpdate: String,
    val followed: Boolean = false,
    val verified: Boolean = true
)

data class PollOption(val label: String, val votes: Int)

fun parsePollOptions(raw: String?): List<PollOption> {
    if (raw.isNullOrBlank()) return emptyList()
    return raw.split("|").mapNotNull { part ->
        val split = part.split("::")
        if (split.size == 2) PollOption(split[0], split[1].toIntOrNull() ?: 0) else null
    }
}

fun encodePollOptions(options: List<PollOption>): String =
    options.joinToString("|") { "${it.label.replace("|", " ").replace("::", " ")}::${it.votes}" }

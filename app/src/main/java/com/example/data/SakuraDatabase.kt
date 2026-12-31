package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@Database(
    entities = [
        ChatEntity::class,
        MessageEntity::class,
        StatusEntity::class,
        CallLogEntity::class,
        LinkedDeviceEntity::class,
        ChannelEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class SakuraDatabase : RoomDatabase() {
    abstract fun sakuraDao(): SakuraDao

    companion object {
        const val AI_CHAT_ID = "sakura_ai"

        @Volatile
        private var INSTANCE: SakuraDatabase? = null

        fun getInstance(context: Context): SakuraDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SakuraDatabase::class.java,
                    "sakura_chat.db"
                ).build().also { db ->
                    INSTANCE = db
                    CoroutineScope(Dispatchers.IO).launch {
                        seedIfEmpty(db.sakuraDao())
                    }
                }
            }
        }

        private suspend fun seedIfEmpty(dao: SakuraDao) {
            if (dao.observeChats().first().isNotEmpty()) return
            val now = System.currentTimeMillis()
            val min = 60_000L
            val hr = 3_600_000L

            val chats = listOf(
                ChatEntity(
                    id = AI_CHAT_ID,
                    name = "Sakura AI",
                    subtitle = "Sample AI Companion • Offline Preview",
                    avatarEmoji = "✨",
                    avatarColorIndex = 1,
                    type = ChatType.AI.name,
                    lastMessage = "Ask me anything — anime recs, haikus, or ideas! 🌸",
                    lastMessageTime = now - 2 * min,
                    lastMessageOutgoing = false,
                    pinned = true,
                    favorite = true,
                    online = true,
                    memberCount = 1
                ),
                ChatEntity(
                    id = "yuki",
                    name = "Yuki Tanaka",
                    subtitle = "online • listening to lo-fi 🎧",
                    avatarEmoji = "🌸",
                    avatarColorIndex = 0,
                    type = ChatType.DIRECT.name,
                    lastMessage = "Did you watch the new episode tonight? 😭🔥",
                    lastMessageTime = now - 6 * min,
                    unreadCount = 2,
                    pinned = true,
                    favorite = true,
                    online = true
                ),
                ChatEntity(
                    id = "shibuya_squad",
                    name = "Shibuya Squad ⛩️",
                    subtitle = "Yuki, Ren, Aoi, Haru, You",
                    avatarEmoji = "🗼",
                    avatarColorIndex = 2,
                    type = ChatType.GROUP.name,
                    lastMessage = "Ren: Poll — Friday anime marathon movie? 🍿",
                    lastMessageTime = now - 24 * min,
                    unreadCount = 5,
                    favorite = true,
                    online = true,
                    communityGroup = "Sakura Studio Hub",
                    memberCount = 5
                ),
                ChatEntity(
                    id = "ren",
                    name = "Ren Sato",
                    subtitle = "last seen 18m ago",
                    avatarEmoji = "⚡",
                    avatarColorIndex = 7,
                    type = ChatType.DIRECT.name,
                    lastMessage = "Check out this Kyoto night wallpaper ✨",
                    lastMessageTime = now - 48 * min,
                    lastMessageOutgoing = true,
                    lastMessageStatus = MessageStatus.READ.name,
                    online = false
                ),
                ChatEntity(
                    id = "aoi",
                    name = "Aoi Nakamura",
                    subtitle = "online • sketching chibi art 🎨",
                    avatarEmoji = "🌙",
                    avatarColorIndex = 6,
                    type = ChatType.DIRECT.name,
                    lastMessage = "Sent a voice note (0:14)",
                    lastMessageTime = now - 2 * hr,
                    unreadCount = 1,
                    online = true
                ),
                ChatEntity(
                    id = "ghibli_club",
                    name = "Ghibli Art Club",
                    subtitle = "Aoi, Mei, Sora, +18 members",
                    avatarEmoji = "🍃",
                    avatarColorIndex = 3,
                    type = ChatType.GROUP.name,
                    lastMessage = "Mei: New watercolor tutorial is up! 🖌️",
                    lastMessageTime = now - 5 * hr,
                    muted = true,
                    communityGroup = "Midnight Manga Club",
                    memberCount = 21
                ),
                ChatEntity(
                    id = "haru",
                    name = "Haru Fujimoto",
                    subtitle = "last seen today at 2:15 PM",
                    avatarEmoji = "🎧",
                    avatarColorIndex = 4,
                    type = ChatType.DIRECT.name,
                    lastMessage = "Sounds good! See you at the ramen spot 🍜",
                    lastMessageTime = now - 9 * hr,
                    lastMessageOutgoing = true,
                    lastMessageStatus = MessageStatus.DELIVERED.name
                ),
                ChatEntity(
                    id = "archived_cosplay",
                    name = "Cosplay Expo 2027",
                    subtitle = "Archived group • 14 members",
                    avatarEmoji = "🎭",
                    avatarColorIndex = 5,
                    type = ChatType.GROUP.name,
                    lastMessage = "Tickets open next spring!",
                    lastMessageTime = now - 36 * hr,
                    archived = true,
                    communityGroup = "Sakura Studio Hub",
                    memberCount = 14
                ),
                ChatEntity(
                    id = "lofi_announcements",
                    name = "Tokyo Lo-Fi Lounge",
                    subtitle = "Community Announcements • 42 members",
                    avatarEmoji = "📻",
                    avatarColorIndex = 2,
                    type = ChatType.COMMUNITY.name,
                    lastMessage = "Late night study stream starts at 9 PM JST 🎶",
                    lastMessageTime = now - 14 * hr,
                    communityGroup = "Tokyo Lo-Fi Lounge",
                    memberCount = 42
                )
            )
            dao.insertChats(chats)

            val messages = listOf(
                // Sakura AI initial welcome
                MessageEntity(
                    chatId = AI_CHAT_ID,
                    senderName = "Sakura AI",
                    isOutgoing = false,
                    text = "Konnichiwa! I'm Sakura AI 🌸\n\nNote: Live Gemini responses require Firebase setup (currently declined). Until Firebase is enabled, I'll reply with clearly labeled sample responses so you can explore the full chat experience!",
                    timestamp = now - 2 * min,
                    isAiSampleNotice = true
                ),
                // Yuki chat
                MessageEntity(
                    chatId = "yuki",
                    senderName = "Yuki Tanaka",
                    isOutgoing = false,
                    text = "Hey! Have you updated your SakuraChat wallpaper yet? The Tokyo Sunset one looks insane 🌅✨",
                    timestamp = now - 22 * min,
                    reaction = "❤️"
                ),
                MessageEntity(
                    chatId = "yuki",
                    senderName = "You",
                    isOutgoing = true,
                    text = "Yesss! I switched to Sakura Shrine night mode with floating petals 🌸",
                    timestamp = now - 15 * min,
                    status = MessageStatus.READ.name
                ),
                MessageEntity(
                    chatId = "yuki",
                    senderName = "Yuki Tanaka",
                    isOutgoing = false,
                    text = "Did you watch the new episode tonight? 😭🔥",
                    timestamp = now - 6 * min,
                    starred = true
                ),
                // Shibuya Squad group
                MessageEntity(
                    chatId = "shibuya_squad",
                    senderName = "Aoi Nakamura",
                    isOutgoing = false,
                    text = "Who is bringing snacks for Friday night watch party? 🍡🍵",
                    timestamp = now - 45 * min
                ),
                MessageEntity(
                    chatId = "shibuya_squad",
                    senderName = "You",
                    isOutgoing = true,
                    text = "I'll grab matcha mochi and ramune! 🥤",
                    timestamp = now - 38 * min,
                    status = MessageStatus.READ.name,
                    reaction = "🔥"
                ),
                MessageEntity(
                    chatId = "shibuya_squad",
                    senderName = "Ren Sato",
                    isOutgoing = false,
                    text = "Friday anime marathon movie? 🍿",
                    type = MessageType.POLL.name,
                    timestamp = now - 24 * min,
                    pollOptions = encodePollOptions(
                        listOf(
                            PollOption("Your Name ✨", 4),
                            PollOption("Spirited Away 🐉", 3),
                            PollOption("Suzume 🚪", 2)
                        )
                    )
                ),
                // Ren chat
                MessageEntity(
                    chatId = "ren",
                    senderName = "Ren Sato",
                    isOutgoing = false,
                    text = "Yo! Linked my laptop to SakuraChat Web — super smooth! 💻",
                    timestamp = now - 90 * min
                ),
                MessageEntity(
                    chatId = "ren",
                    senderName = "You",
                    isOutgoing = true,
                    text = "Check out this Kyoto night wallpaper ✨",
                    timestamp = now - 48 * min,
                    status = MessageStatus.READ.name
                ),
                // Aoi chat
                MessageEntity(
                    chatId = "aoi",
                    senderName = "Aoi Nakamura",
                    isOutgoing = false,
                    text = "Listening to the new soundtrack while painting!",
                    type = MessageType.VOICE.name,
                    voiceDurationSec = 14,
                    timestamp = now - 2 * hr
                ),
                // Ghibli Club
                MessageEntity(
                    chatId = "ghibli_club",
                    senderName = "Mei",
                    isOutgoing = false,
                    text = "New watercolor tutorial is up! Check the sky blending technique 🖌️☁️",
                    timestamp = now - 5 * hr
                ),
                // Haru
                MessageEntity(
                    chatId = "haru",
                    senderName = "Haru Fujimoto",
                    isOutgoing = false,
                    text = "Ramen tonight at 7?",
                    timestamp = now - 10 * hr
                ),
                MessageEntity(
                    chatId = "haru",
                    senderName = "You",
                    isOutgoing = true,
                    text = "Sounds good! See you at the ramen spot 🍜",
                    timestamp = now - 9 * hr,
                    status = MessageStatus.DELIVERED.name
                )
            )
            dao.insertMessages(messages)

            val statuses = listOf(
                StatusEntity(
                    authorName = "Yuki Tanaka",
                    avatarEmoji = "🌸",
                    avatarColorIndex = 0,
                    caption = "Shinjuku cherry blossoms glowing under moonlight tonight! 🌸🌙",
                    wallpaperId = AppWallpaper.SAKURA_NIGHT.id,
                    timestamp = now - 35 * min,
                    viewed = false,
                    likes = 12
                ),
                StatusEntity(
                    authorName = "Ren Sato",
                    avatarEmoji = "⚡",
                    avatarColorIndex = 7,
                    caption = "That golden-hour sky felt straight out of an anime film 🌅✨",
                    wallpaperId = AppWallpaper.TOKYO_SUNSET.id,
                    timestamp = now - 2 * hr,
                    viewed = false,
                    likes = 8
                ),
                StatusEntity(
                    authorName = "Aoi Nakamura",
                    avatarEmoji = "🌙",
                    avatarColorIndex = 6,
                    caption = "Late-night firefly forest sketch in progress 🍃💫",
                    wallpaperId = AppWallpaper.MYSTIC_FOREST.id,
                    timestamp = now - 4 * hr,
                    viewed = true,
                    likes = 19
                )
            )
            dao.insertStatuses(statuses)

            val calls = listOf(
                CallLogEntity(
                    contactName = "Yuki Tanaka",
                    avatarEmoji = "🌸",
                    avatarColorIndex = 0,
                    kind = CallKind.VIDEO.name,
                    direction = CallDirection.INCOMING.name,
                    timestamp = now - 42 * min,
                    durationSec = 415
                ),
                CallLogEntity(
                    contactName = "Shibuya Squad ⛩️",
                    avatarEmoji = "🗼",
                    avatarColorIndex = 2,
                    kind = CallKind.VIDEO.name,
                    direction = CallDirection.MISSED.name,
                    timestamp = now - 3 * hr,
                    durationSec = 0
                ),
                CallLogEntity(
                    contactName = "Ren Sato",
                    avatarEmoji = "⚡",
                    avatarColorIndex = 7,
                    kind = CallKind.VOICE.name,
                    direction = CallDirection.OUTGOING.name,
                    timestamp = now - 11 * hr,
                    durationSec = 188
                ),
                CallLogEntity(
                    contactName = "Haru Fujimoto",
                    avatarEmoji = "🎧",
                    avatarColorIndex = 4,
                    kind = CallKind.VOICE.name,
                    direction = CallDirection.MISSED.name,
                    timestamp = now - 26 * hr,
                    durationSec = 0
                )
            )
            dao.insertCalls(calls)

            val devices = listOf(
                LinkedDeviceEntity(
                    deviceName = "MacBook Pro 14\"",
                    platform = "MacBook",
                    browser = "Sakura Desktop • macOS",
                    location = "Tokyo, JP",
                    lastActive = "Active now",
                    linkedAt = now - 4 * hr,
                    active = true
                ),
                LinkedDeviceEntity(
                    deviceName = "iPad Air M2",
                    platform = "iPad",
                    browser = "Safari • Sakura Web",
                    location = "Colombo, LK",
                    lastActive = "Last active today, 10:15 AM",
                    linkedAt = now - 2 * 24 * hr,
                    active = false
                )
            )
            dao.insertLinkedDevices(devices)

            val channels = listOf(
                ChannelEntity(
                    id = "ch_anime_daily",
                    name = "Anime Pulse Daily",
                    description = "Seasonal releases, trailers & studio news",
                    avatarEmoji = "🎬",
                    avatarColorIndex = 0,
                    followersCount = "1.4M followers",
                    latestUpdate = "Spring 2027 key visuals just dropped! ✨",
                    followed = true
                ),
                ChannelEntity(
                    id = "ch_lofi_tokyo",
                    name = "Lo-Fi Tokyo Beats",
                    description = "Chill anime-inspired study playlists",
                    avatarEmoji = "🎧",
                    avatarColorIndex = 1,
                    followersCount = "892K followers",
                    latestUpdate = "New midnight rain mix is live ☔🎶",
                    followed = true
                ),
                ChannelEntity(
                    id = "ch_kyoto_art",
                    name = "Kyoto Aesthetic Walls",
                    description = "Daily 4K anime phone wallpapers",
                    avatarEmoji = "🖼️",
                    avatarColorIndex = 6,
                    followersCount = "640K followers",
                    latestUpdate = "Sakura lantern collection added! 🌸",
                    followed = false
                ),
                ChannelEntity(
                    id = "ch_manga_drop",
                    name = "Manga Chapter Drop",
                    description = "Release alerts & spoiler-free reviews",
                    avatarEmoji = "📚",
                    avatarColorIndex = 3,
                    followersCount = "410K followers",
                    latestUpdate = "Top 5 cozy slice-of-life picks this week",
                    followed = false
                )
            )
            dao.insertChannels(channels)
        }
    }
}

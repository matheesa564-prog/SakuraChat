package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SakuraDao {
    // Chats
    @Query("SELECT * FROM chats ORDER BY pinned DESC, lastMessageTime DESC")
    fun observeChats(): Flow<List<ChatEntity>>

    @Query("SELECT * FROM chats WHERE id = :chatId LIMIT 1")
    fun observeChat(chatId: String): Flow<ChatEntity?>

    @Query("SELECT * FROM chats WHERE id = :chatId LIMIT 1")
    suspend fun getChatById(chatId: String): ChatEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertChat(chat: ChatEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChats(chats: List<ChatEntity>)

    @Update
    suspend fun updateChat(chat: ChatEntity)

    @Query("DELETE FROM chats WHERE id = :chatId")
    suspend fun deleteChat(chatId: String)

    // Messages
    @Query("SELECT * FROM messages WHERE chatId = :chatId ORDER BY timestamp ASC, id ASC")
    fun observeMessages(chatId: String): Flow<List<MessageEntity>>

    @Query("SELECT * FROM messages WHERE starred = 1 ORDER BY timestamp DESC")
    fun observeStarredMessages(): Flow<List<MessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: MessageEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessages(messages: List<MessageEntity>)

    @Query("UPDATE messages SET reaction = :reaction WHERE id = :messageId")
    suspend fun setReaction(messageId: Long, reaction: String?)

    @Query("UPDATE messages SET starred = :starred WHERE id = :messageId")
    suspend fun setStarred(messageId: Long, starred: Boolean)

    @Query("UPDATE messages SET status = :status WHERE chatId = :chatId AND isOutgoing = 1")
    suspend fun markOutgoingStatus(chatId: String, status: String)

    @Query("UPDATE messages SET pollOptions = :pollOptions, pollVotedIndex = :votedIndex WHERE id = :messageId")
    suspend fun updatePoll(messageId: Long, pollOptions: String, votedIndex: Int)

    @Query("DELETE FROM messages WHERE id = :messageId")
    suspend fun deleteMessage(messageId: Long)

    @Query("DELETE FROM messages WHERE chatId = :chatId")
    suspend fun clearChatMessages(chatId: String)

    // Statuses
    @Query("SELECT * FROM statuses ORDER BY isMine DESC, timestamp DESC")
    fun observeStatuses(): Flow<List<StatusEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStatus(status: StatusEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStatuses(statuses: List<StatusEntity>)

    @Query("UPDATE statuses SET viewed = 1 WHERE id = :statusId")
    suspend fun markStatusViewed(statusId: Long)

    @Query("UPDATE statuses SET likes = likes + 1 WHERE id = :statusId")
    suspend fun likeStatus(statusId: Long)

    // Calls
    @Query("SELECT * FROM call_logs ORDER BY timestamp DESC")
    fun observeCalls(): Flow<List<CallLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCall(call: CallLogEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCalls(calls: List<CallLogEntity>)

    @Query("DELETE FROM call_logs WHERE id = :callId")
    suspend fun deleteCall(callId: Long)

    @Query("DELETE FROM call_logs")
    suspend fun clearCalls()

    // Linked Devices
    @Query("SELECT * FROM linked_devices ORDER BY active DESC, linkedAt DESC")
    fun observeLinkedDevices(): Flow<List<LinkedDeviceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLinkedDevice(device: LinkedDeviceEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLinkedDevices(devices: List<LinkedDeviceEntity>)

    @Query("DELETE FROM linked_devices WHERE id = :deviceId")
    suspend fun deleteLinkedDevice(deviceId: Long)

    // Channels
    @Query("SELECT * FROM channels ORDER BY followed DESC, name ASC")
    fun observeChannels(): Flow<List<ChannelEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChannels(channels: List<ChannelEntity>)

    @Query("UPDATE channels SET followed = :followed WHERE id = :channelId")
    suspend fun setChannelFollowed(channelId: String, followed: Boolean)
}

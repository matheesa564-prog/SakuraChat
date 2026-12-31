package com.example.data

import kotlinx.coroutines.flow.Flow

class SakuraRepository(
    private val dao: SakuraDao,
    val preferences: PreferencesManager,
    val aiRepository: AiRepository = PlaceholderAiRepository()
) {
    val chats: Flow<List<ChatEntity>> = dao.observeChats()
    val starredMessages: Flow<List<MessageEntity>> = dao.observeStarredMessages()
    val statuses: Flow<List<StatusEntity>> = dao.observeStatuses()
    val calls: Flow<List<CallLogEntity>> = dao.observeCalls()
    val linkedDevices: Flow<List<LinkedDeviceEntity>> = dao.observeLinkedDevices()
    val channels: Flow<List<ChannelEntity>> = dao.observeChannels()

    fun observeChat(chatId: String): Flow<ChatEntity?> = dao.observeChat(chatId)
    fun observeMessages(chatId: String): Flow<List<MessageEntity>> = dao.observeMessages(chatId)

    suspend fun getChatById(chatId: String): ChatEntity? = dao.getChatById(chatId)
    suspend fun upsertChat(chat: ChatEntity) = dao.upsertChat(chat)
    suspend fun updateChat(chat: ChatEntity) = dao.updateChat(chat)
    suspend fun deleteChat(chatId: String) {
        dao.clearChatMessages(chatId)
        dao.deleteChat(chatId)
    }

    suspend fun insertMessage(message: MessageEntity): Long = dao.insertMessage(message)
    suspend fun setReaction(messageId: Long, reaction: String?) = dao.setReaction(messageId, reaction)
    suspend fun setStarred(messageId: Long, starred: Boolean) = dao.setStarred(messageId, starred)
    suspend fun markOutgoingStatus(chatId: String, status: String) = dao.markOutgoingStatus(chatId, status)
    suspend fun updatePoll(messageId: Long, pollOptions: String, votedIndex: Int) =
        dao.updatePoll(messageId, pollOptions, votedIndex)
    suspend fun deleteMessage(messageId: Long) = dao.deleteMessage(messageId)
    suspend fun clearChatMessages(chatId: String) = dao.clearChatMessages(chatId)

    suspend fun insertStatus(status: StatusEntity) = dao.insertStatus(status)
    suspend fun markStatusViewed(statusId: Long) = dao.markStatusViewed(statusId)
    suspend fun likeStatus(statusId: Long) = dao.likeStatus(statusId)

    suspend fun insertCall(call: CallLogEntity) = dao.insertCall(call)
    suspend fun deleteCall(callId: Long) = dao.deleteCall(callId)
    suspend fun clearCalls() = dao.clearCalls()

    suspend fun insertLinkedDevice(device: LinkedDeviceEntity) = dao.insertLinkedDevice(device)
    suspend fun deleteLinkedDevice(deviceId: Long) = dao.deleteLinkedDevice(deviceId)

    suspend fun setChannelFollowed(channelId: String, followed: Boolean) =
        dao.setChannelFollowed(channelId, followed)
}

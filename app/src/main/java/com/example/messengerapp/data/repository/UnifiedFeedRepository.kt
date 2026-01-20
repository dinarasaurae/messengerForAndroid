package com.example.messengerapp.data.repository

import android.util.Log
import com.example.messengerapp.data.dao.FeedItemDao
import com.example.messengerapp.data.dao.ApiMessageDao
import com.example.messengerapp.data.model.FeedItem
import com.example.messengerapp.data.model.FeedItemType
import com.example.messengerapp.data.model.FeedSource
import com.example.messengerapp.data.model.ApiMessage
import kotlinx.coroutines.flow.Flow

class UnifiedFeedRepository(
    private val feedItemDao: FeedItemDao,
    private val chatsRepository: ChatsRepository,
    private val apiMessageDao: ApiMessageDao
) {

    private val tag = "UnifiedFeedRepository"


    val allFeedItems: Flow<List<FeedItem>> = feedItemDao.getAllFeedItems()

    suspend fun loadLocalChats() {
        try {
            Log.d(tag, "Loading local chats")
            val chats = chatsRepository.getChats()
            val feedItems = chats.mapNotNull { chat ->
                chat.lastMessage?.let { lastMessage ->
                    FeedItem(
                        id = "local_${chat.id}",
                        type = FeedItemType.LOCAL_CHAT,
                        title = chat.user.name,
                        body = lastMessage.text,
                        authorId = null,
                        timestamp = lastMessage.timestamp,
                        source = FeedSource.LOCAL,
                        chatId = chat.id,
                        unreadCount = chat.unreadCount
                    )
                }
            }
            feedItemDao.insertFeedItems(feedItems)
            Log.d(tag, "Loaded ${feedItems.size} local chats")
        } catch (e: Exception) {
            Log.e(tag, "Error loading local chats", e)
        }
    }

    suspend fun refreshApiPosts(): Result<List<FeedItem>> {
        return try {
            Log.d(tag, "Refreshing API posts from MessageRepository data")

            val apiMessages = apiMessageDao.getAllMessagesSync()
            Log.d(tag, "Retrieved ${apiMessages.size} API messages from database")

            val feedItems = apiMessages.map { apiMsg ->
                FeedItem(
                    id = "api_${apiMsg.id}",
                    type = FeedItemType.API_POST,
                    title = apiMsg.senderName,
                    body = apiMsg.text,
                    authorId = apiMsg.senderId.toIntOrNull(),
                    timestamp = apiMsg.timestamp,
                    source = FeedSource.API
                )
            }

            feedItemDao.deleteApiPosts()
            feedItemDao.insertFeedItems(feedItems)

            Log.d(tag, "Successfully saved ${feedItems.size} API posts")
            Result.success(feedItems)
        } catch (e: Exception) {
            Log.e(tag, "Error refreshing API posts from database", e)
            Result.failure(e)
        }
    }

}
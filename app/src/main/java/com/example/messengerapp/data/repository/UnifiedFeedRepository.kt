package com.example.messengerapp.data.repository

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.Log
import com.example.messengerapp.data.api.RetrofitClient
import com.example.messengerapp.data.dao.FeedItemDao
import com.example.messengerapp.data.model.FeedItem
import com.example.messengerapp.data.model.FeedItemType
import com.example.messengerapp.data.model.FeedSource
import com.example.messengerapp.data.model.ApiMessage
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class UnifiedFeedRepository(
    private val feedItemDao: FeedItemDao,
    private val chatsRepository: ChatsRepository,
    private val context: Context
) {

    private val tag = "UnifiedFeedRepository"
    private val apiService = RetrofitClient.apiService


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
            Log.d(tag, "Refreshing API posts")

            if (!isNetworkAvailable()) {
                Log.w(tag, "No internet connection")
                return Result.failure(Exception("No internet connection"))
            }

            val response = apiService.getAllComments(limit = 10)
            if (response.isSuccessful) {
                val commentsResponse = response.body()
                if (commentsResponse != null) {
                    Log.d(tag, "Received ${commentsResponse.comments.size} API comments")

                    // Convert CommentResponse to ApiMessage for database storage
                    val currentTime = System.currentTimeMillis()
                    val apiMessages = commentsResponse.comments.mapIndexed { index, comment ->
                        ApiMessage(
                            id = comment.id,
                            chatId = "post_${comment.postId}",
                            senderId = comment.user.id.toString(),
                            text = comment.body,

                            timestamp = currentTime + (60000L * (commentsResponse.comments.size - index)),
                            isRead = false,
                            isFromMe = false,
                            likes = comment.likes,
                            senderName = comment.user.fullName,
                            senderUsername = comment.user.username
                        )
                    }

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
                } else {
                    Log.e(tag, "Empty posts response")
                    Result.failure(Exception("Empty response"))
                }
            } else {
                Log.e(tag, "Server error: ${response.code()}")
                Result.failure(Exception("Server error: ${response.code()}"))
            }
        } catch (e: Exception) {
            Log.e(tag, "Error refreshing API posts", e)
            Result.failure(e)
        }
    }

    suspend fun clearApiPosts() {
        try {
            Log.d(tag, "Clearing API posts from cache")
            feedItemDao.deleteApiPosts()
        } catch (e: Exception) {
            Log.e(tag, "Error clearing API posts", e)
        }
    }

    suspend fun createLocalChat(name: String, message: String) {
        try {
            val chatId = UUID.randomUUID().toString()
            val feedItem = FeedItem(
                id = "local_$chatId",
                type = FeedItemType.LOCAL_CHAT,
                title = name,
                body = message,
                authorId = null,
                timestamp = System.currentTimeMillis(),
                source = FeedSource.LOCAL,
                chatId = chatId,
                unreadCount = 0
            )
            feedItemDao.insertFeedItem(feedItem)
            Log.d(tag, "Created new local chat: $name")
        } catch (e: Exception) {
            Log.e(tag, "Error creating local chat", e)
        }
    }

    private fun isNetworkAvailable(): Boolean {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = connectivityManager.activeNetwork ?: return false
        val activeNetwork = connectivityManager.getNetworkCapabilities(network) ?: return false

        return when {
            activeNetwork.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> true
            activeNetwork.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> true
            activeNetwork.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> true
            else -> false
        }
    }
}
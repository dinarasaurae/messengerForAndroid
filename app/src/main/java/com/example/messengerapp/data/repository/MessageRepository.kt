package com.example.messengerapp.data.repository

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.example.messengerapp.data.api.RetrofitClient
import com.example.messengerapp.data.dao.ApiMessageDao
import com.example.messengerapp.data.model.ApiMessage
import com.example.messengerapp.data.model.CommentResponse
import com.example.messengerapp.service.SyncTrackingService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import retrofit2.HttpException
import java.io.IOException

class MessageRepository(
    private val apiMessageDao: ApiMessageDao,
    private val context: Context
) {

    private val apiService = RetrofitClient.apiService
    private val syncTracker = SyncTrackingService.getInstance()

    sealed class Result<out T> {
        data class Success<T>(val data: T) : Result<T>()
        data class Error(val message: String) : Result<Nothing>()
        object Loading : Result<Nothing>()
    }


    suspend fun refreshMessages(syncType: SyncTrackingService.SyncType = SyncTrackingService.SyncType.INITIAL_LOAD): Result<List<ApiMessage>> {
        return try {
            if (!isNetworkAvailable()) {
                return Result.Error("No internet connection")
            }

            val response = apiService.getAllComments(limit = 20)
            if (response.isSuccessful) {
                val commentsResponse = response.body()
                if (commentsResponse != null) {
                    val apiMessages = commentsResponse.comments.mapIndexed { index, comment ->
                        ApiMessage(
                            id = comment.id,
                            chatId = "post_${comment.postId}",
                            senderId = comment.user.id.toString(),
                            text = comment.body,

                            timestamp = System.currentTimeMillis() - (3 * 24 * 60 * 60 * 1000L) - (index * 60 * 60 * 1000L),
                            isRead = false,
                            isFromMe = false,
                            likes = comment.likes,
                            senderName = comment.user.fullName,
                            senderUsername = comment.user.username
                        )
                    }

                    val messagesToTrack = if (syncType == SyncTrackingService.SyncType.INITIAL_LOAD) {
                        apiMessages
                    } else {
                        val existingMessages = apiMessageDao.getMessageIdsSync()
                        apiMessages.filter { newMessage ->
                            !existingMessages.contains(newMessage.id)
                        }
                    }

                    apiMessageDao.deleteAllMessages()
                    apiMessageDao.insertMessages(apiMessages)

                    syncTracker.trackMessageSync(
                        messagesToTrack,
                        syncType,
                        context
                    )

                    Result.Success(apiMessages)
                } else {
                    Result.Error("Empty response")
                }
            } else {
                Result.Error("Server error: ${response.code()}")
            }
        } catch (e: HttpException) {
            Result.Error("Network error: ${e.message}")
        } catch (e: IOException) {
            Result.Error("Connection error: ${e.message}")
        } catch (e: Exception) {
            Result.Error("Unexpected error: ${e.message}")
        }
    }


    suspend fun manualRefresh(): Result<List<ApiMessage>> {
        return try {
            if (!isNetworkAvailable()) {
                return Result.Error("No internet connection")
            }

            val existingCount = apiMessageDao.getMessagesCount()

            val response = apiService.getAllComments(limit = 5, skip = existingCount)
            if (response.isSuccessful) {
                val commentsResponse = response.body()
                if (commentsResponse != null && commentsResponse.comments.isNotEmpty()) {
                    val newApiMessages = commentsResponse.comments.mapIndexed { index, comment ->
                        ApiMessage(
                            id = comment.id + existingCount + 1000,
                            chatId = "post_${comment.postId}",
                            senderId = comment.user.id.toString(),
                            text = "🆕 ${comment.body}",
                            timestamp = System.currentTimeMillis() - (index * 10000L),
                            isRead = false,
                            isFromMe = false,
                            likes = comment.likes,
                            senderName = comment.user.fullName,
                            senderUsername = comment.user.username
                        )
                    }
                    apiMessageDao.insertMessages(newApiMessages)

                    syncTracker.trackMessageSync(
                        newApiMessages,
                        SyncTrackingService.SyncType.MANUAL_REFRESH,
                        context
                    )

                    Result.Success(newApiMessages)
                } else {
                    syncTracker.trackMessageSync(
                        emptyList<ApiMessage>(),
                        SyncTrackingService.SyncType.MANUAL_REFRESH,
                        context
                    )
                    Result.Error("No new messages available")
                }
            } else {
                Result.Error("Server error: ${response.code()}")
            }
        } catch (e: Exception) {
            Result.Error("Failed to refresh: ${e.message}")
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
package com.example.messengerapp.data.repository

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.example.messengerapp.data.api.RetrofitClient
import com.example.messengerapp.data.dao.ApiMessageDao
import com.example.messengerapp.data.model.ApiMessage
import com.example.messengerapp.data.model.CommentResponse
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import retrofit2.HttpException
import java.io.IOException

class MessageRepository(
    private val apiMessageDao: ApiMessageDao,
    private val context: Context
) {

    private val apiService = RetrofitClient.apiService

    sealed class Result<out T> {
        data class Success<T>(val data: T) : Result<T>()
        data class Error(val message: String) : Result<Nothing>()
        object Loading : Result<Nothing>()
    }

    fun getMessages(): Flow<Result<List<ApiMessage>>> = flow {
        emit(Result.Loading)

        try {
            val cachedMessages = apiMessageDao.getAllMessages()
            cachedMessages.collect { localMessages ->
                if (localMessages.isNotEmpty()) {
                    emit(Result.Success(localMessages))
                }
            }

            if (isNetworkAvailable()) {
                refreshMessages()
            }
        } catch (e: Exception) {
            emit(Result.Error("Failed to load messages: ${e.message}"))
        }
    }

    suspend fun refreshMessages(): Result<List<ApiMessage>> {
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

                    apiMessageDao.deleteAllMessages()
                    apiMessageDao.insertMessages(apiMessages)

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

    suspend fun getMessageById(id: Int): Result<ApiMessage> {
        return try {
            val cachedMessage = apiMessageDao.getMessageById(id)
            if (cachedMessage != null) {
                return Result.Success(cachedMessage)
            }

            if (isNetworkAvailable()) {
                val response = apiService.getCommentById(id)
                if (response.isSuccessful) {
                    val comment = response.body()
                    if (comment != null) {
                        val apiMessage = ApiMessage(
                            id = comment.id,
                            chatId = "post_${comment.postId}",
                            senderId = comment.user.id.toString(),
                            text = comment.body,
                            timestamp = System.currentTimeMillis(),
                            isRead = false,
                            isFromMe = false,
                            likes = comment.likes,
                            senderName = comment.user.fullName,
                            senderUsername = comment.user.username
                        )
                        apiMessageDao.insertMessage(apiMessage)
                        Result.Success(apiMessage)
                    } else {
                        Result.Error("Message not found")
                    }
                } else {
                    Result.Error("Server error: ${response.code()}")
                }
            } else {
                Result.Error("No internet connection and message not cached")
            }
        } catch (e: Exception) {
            Result.Error("Failed to get message: ${e.message}")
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
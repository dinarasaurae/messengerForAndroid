package com.example.messengerapp.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

data class CommentsResponse(
    val comments: List<CommentResponse>,
    val total: Int,
    val skip: Int,
    val limit: Int
)

data class CommentResponse(
    val id: Int,
    val body: String,
    @SerializedName("postId")
    val postId: Int,
    val likes: Int = 0,
    val user: UserInfo
)

data class UserInfo(
    val id: Int,
    val username: String,
    val fullName: String
)

@Entity(tableName = "api_messages")
data class ApiMessage(
    @PrimaryKey
    val id: Int,
    val chatId: String,
    val senderId: String,
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false,
    val isFromMe: Boolean = false,
    val likes: Int = 0,
    val isLikedByMe: Boolean = false,

    val senderName: String,
    val senderUsername: String
)
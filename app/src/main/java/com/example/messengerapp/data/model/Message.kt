package com.example.messengerapp.data.model

data class Message(
    val id: String,
    val chatId: String,
    val senderId: String,
    val senderName: String = "",
    val senderAvatar: String = "",
    val text: String,
    val timestamp: Long,
    val isRead: Boolean = false,
    val isFromMe: Boolean = false,
    val likesCount: Int = 0,
    val isLikedByMe: Boolean = false
)
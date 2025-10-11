package com.example.messengerapp.data.model

data class Chat(
    val id: String,
    val user: User,
    val lastMessage: Message?,
    val unreadCount: Int = 0,
    val isPinned: Boolean = false
)
package com.example.messengerapp.data.repository

import com.example.messengerapp.data.model.Chat
import com.example.messengerapp.data.model.Message
import com.example.messengerapp.data.model.User

class ChatsRepository {

    fun getChats(): List<Chat> {
        val baseTime = System.currentTimeMillis() - (3 * 24 * 60 * 60 * 1000L)
        return listOf(
            Chat(
                id = "1",
                user = User(
                    id = "user1",
                    name = "МАГА",
                    isOnline = true
                ),
                lastMessage = Message(
                    id = "msg1",
                    chatId = "1",
                    senderId = "user1",
                    senderName = "МАГА",
                    senderAvatar = "",
                    text = "Жду вас у парадной",
                    timestamp = baseTime - (1 * 60 * 60 * 1000L),
                    isFromMe = false,
                    likesCount = 3,
                    isLikedByMe = false
                ),
                unreadCount = 2
            ),
            Chat(
                id = "2",
                user = User(
                    id = "user2",
                    name = "HR",
                    isOnline = false
                ),
                lastMessage = Message(
                    id = "msg2",
                    chatId = "2",
                    senderId = "user2",
                    senderName = "HR",
                    senderAvatar = "",
                    text = "Отказ, решили продолжить с другим кандидатою",
                    timestamp = baseTime - (2 * 60 * 60 * 1000L),
                    isFromMe = false,
                    likesCount = 0,
                    isLikedByMe = false
                ),
                unreadCount = 0
            ),
            Chat(
                id = "3",
                user = User(
                    id = "user3",
                    name = "jagermeister",
                    isOnline = true
                ),
                lastMessage = Message(
                    id = "msg3",
                    chatId = "3",
                    senderId = "user3",
                    senderName = "jagermeister",
                    senderAvatar = "",
                    text = "Ну давай раскумаримся",
                    timestamp = baseTime - (3 * 60 * 60 * 1000L),
                    isFromMe = false,
                    likesCount = 5,
                    isLikedByMe = true
                ),
                unreadCount = 1
            ),
            Chat(
                id = "4",
                user = User(
                    id = "user4",
                    name = "LenS",
                    isOnline = false
                ),
                lastMessage = Message(
                    id = "msg4",
                    chatId = "4",
                    senderId = "user4",
                    senderName = "LenS",
                    senderAvatar = "",
                    text = "Да прсоснулся я давно",
                    timestamp = baseTime - (4 * 60 * 60 * 1000L),
                    isFromMe = false,
                    likesCount = 1,
                    isLikedByMe = false
                ),
                unreadCount = 0
            ),
            Chat(
                id = "5",
                user = User(
                    id = "user5",
                    name = "Eva",
                    isOnline = true
                ),
                lastMessage = Message(
                    id = "msg5",
                    chatId = "5",
                    senderId = "user5",
                    senderName = "Eva",
                    senderAvatar = "",
                    text = "С днем рождения",
                    timestamp = baseTime - (5 * 60 * 60 * 1000L),
                    isFromMe = false,
                    likesCount = 8,
                    isLikedByMe = true
                ),
                unreadCount = 3
            )
        )
    }
}
package com.example.messengerapp.data.repository

import com.example.messengerapp.data.model.Chat
import com.example.messengerapp.data.model.Message
import com.example.messengerapp.data.model.User

class ChatsRepository {

    fun getChats(): List<Chat> {
        val baseTime = System.currentTimeMillis() - (3 * 24 * 60 * 60 * 1000L) // 3 дня назад как базовое время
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
                    text = "Жду вас у парадной",
                    timestamp = baseTime - (1 * 60 * 60 * 1000L), // 3 дня 1 час назад
                    isFromMe = false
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
                    text = "Отказ, решили продолжить с другим кандидатою",
                    timestamp = baseTime - (2 * 60 * 60 * 1000L), // 3 дня 2 часа назад
                    isFromMe = false
                ),
                unreadCount = 0
            ),
            Chat(
                id = "3",
                user = User(
                    id = "user3",
                    name = "Jagermeister",
                    isOnline = true
                ),
                lastMessage = Message(
                    id = "msg3",
                    chatId = "3",
                    senderId = "user3",
                    text = "Ну давай раскумаримся",
                    timestamp = baseTime - (3 * 60 * 60 * 1000L), // 3 дня 3 часа назад
                    isFromMe = false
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
                    text = "Да прсоснулся я давно",
                    timestamp = baseTime - (4 * 60 * 60 * 1000L), // 3 дня 4 часа назад
                    isFromMe = false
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
                    text = "С днем рождения",
                    timestamp = baseTime - (5 * 60 * 60 * 1000L), // 3 дня 5 часов назад
                    isFromMe = false
                ),
                unreadCount = 3
            )
        )
    }
}
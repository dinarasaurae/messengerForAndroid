package com.example.messengerapp.data.repository

import com.example.messengerapp.data.model.Message

class MessagesRepository {

    fun getMessages(chatId: String): List<Message> {
        val now = System.currentTimeMillis()

        return when (chatId) {
            "1" -> listOf(
                Message(
                    id = "1_1",
                    chatId = chatId,
                    senderId = "user1",
                    text = "Приехал, жду у подъезда",
                    timestamp = now - 600000,
                    isFromMe = false
                ),
                Message(
                    id = "1_2",
                    chatId = chatId,
                    senderId = "me",
                    text = "Выхожу, 2 минуты",
                    timestamp = now - 540000,
                    isFromMe = true
                ),
                Message(
                    id = "1_3",
                    chatId = chatId,
                    senderId = "user1",
                    text = "Жду вас у парадной",
                    timestamp = now - 300000,
                    isFromMe = false
                )
            )

            "2" -> listOf(
                Message(
                    id = "2_1",
                    chatId = chatId,
                    senderId = "me",
                    text = "Добрый день! Хотел узнать статус по заявке",
                    timestamp = now - 7200000,
                    isFromMe = true
                ),
                Message(
                    id = "2_2",
                    chatId = chatId,
                    senderId = "user2",
                    text = "Здравствуйте! Пока рассматриваем кандидатов",
                    timestamp = now - 7000000,
                    isFromMe = false
                ),
                Message(
                    id = "2_3",
                    chatId = chatId,
                    senderId = "user2",
                    text = "Отказ, решили продолжить с другим кандидатою",
                    timestamp = now - 3600000,
                    isFromMe = false
                )
            )

            "3" -> listOf(
                Message(
                    id = "3_1",
                    chatId = chatId,
                    senderId = "user3",
                    text = "Как дела?",
                    timestamp = now - 14400000,
                    isFromMe = false
                ),
                Message(
                    id = "3_2",
                    chatId = chatId,
                    senderId = "me",
                    text = "Да норм, работаю",
                    timestamp = now - 14300000,
                    isFromMe = true
                ),
                Message(
                    id = "3_3",
                    chatId = chatId,
                    senderId = "user3",
                    text = "Ну давай раскумаримся",
                    timestamp = now - 7200000,
                    isFromMe = false
                )
            )

            "4" -> listOf(
                Message(
                    id = "4_1",
                    chatId = chatId,
                    senderId = "me",
                    text = "Привет! Как дела?",
                    timestamp = now - 172800000,
                    isFromMe = true
                ),
                Message(
                    id = "4_2",
                    chatId = chatId,
                    senderId = "user4",
                    text = "Да прсоснулся я давно",
                    timestamp = now - 86400000,
                    isFromMe = false
                )
            )

            "5" -> listOf(
                Message(
                    id = "5_1",
                    chatId = chatId,
                    senderId = "user5",
                    text = "С днем рождения",
                    timestamp = now - 172800000,
                    isFromMe = false
                ),
                Message(
                    id = "5_2",
                    chatId = chatId,
                    senderId = "me",
                    text = "Спасибо большое! 😊",
                    timestamp = now - 172700000,
                    isFromMe = true
                ),
                Message(
                    id = "5_3",
                    chatId = chatId,
                    senderId = "user5",
                    text = "Как отметил?",
                    timestamp = now - 172600000,
                    isFromMe = false
                )
            )

            else -> listOf(
                Message(
                    id = "default_1",
                    chatId = chatId,
                    senderId = "other",
                    text = "Hello! 👋",
                    timestamp = now - 3600000,
                    isFromMe = false
                ),
                Message(
                    id = "default_2",
                    chatId = chatId,
                    senderId = "me",
                    text = "Hi there!",
                    timestamp = now - 3540000,
                    isFromMe = true
                )
            )
        }
    }
}
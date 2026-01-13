package com.example.messengerapp.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.example.messengerapp.data.model.Message
import com.example.messengerapp.service.UserService
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import androidx.core.content.edit

class MessagesRepository(context: Context) {

    private val preferences: SharedPreferences =
        context.getSharedPreferences("message_likes", Context.MODE_PRIVATE)

    private val messagesPrefs: SharedPreferences =
        context.getSharedPreferences("user_messages", Context.MODE_PRIVATE)

    private val userService = UserService(context)
    private val gson = Gson()

    private fun getLikeKey(messageId: String) = "like_$messageId"

    fun toggleLike(messageId: String) {
        val key = getLikeKey(messageId)
        val currentState = preferences.getBoolean(key, false)
        preferences.edit { putBoolean(key, !currentState) }

        if (messageId.contains("api_") && messageId.contains("_initial")) {
            updateApiInitialMessageLike(messageId, !currentState)
        } else if (messageId.startsWith("msg_")) {
            updateUserMessageLike(messageId, !currentState)
        }
    }

    private fun updateApiInitialMessageLike(messageId: String, isLiked: Boolean) {
        val chatId = messageId.replace("_initial", "")
        val key = "api_chat_initial_$chatId"
        val json = messagesPrefs.getString(key, null)

        if (json != null) {
            try {
                val message = gson.fromJson(json, Message::class.java)
                val updatedMessage = message.copy(
                    likesCount = if (isLiked) 1 else 0,
                    isLikedByMe = isLiked
                )
                val updatedJson = gson.toJson(updatedMessage)
                messagesPrefs.edit().putString(key, updatedJson).apply()
            } catch (e: Exception) {
            }
        }
    }

    private fun updateUserMessageLike(messageId: String, isLiked: Boolean) {
        // Пользовательские сообщения хранятся в разных чатах
        // Нужно найти все чаты и обновить сообщение с данным ID
        val allKeys = messagesPrefs.all.keys
        for (key in allKeys) {
            if (key.startsWith("chat_messages_")) {
                val json = messagesPrefs.getString(key, null)
                if (json != null) {
                    try {
                        val type = object : com.google.gson.reflect.TypeToken<List<Message>>() {}.type
                        val messages: List<Message> = gson.fromJson(json, type)
                        val updatedMessages = messages.map { message ->
                            if (message.id == messageId) {
                                message.copy(
                                    likesCount = if (isLiked) 1 else 0,
                                    isLikedByMe = isLiked
                                )
                            } else {
                                message
                            }
                        }
                        if (messages != updatedMessages) {
                            val updatedJson = gson.toJson(updatedMessages)
                            messagesPrefs.edit().putString(key, updatedJson).apply()
                            break
                        }
                    } catch (e: Exception) {
                    }
                }
            }
        }
    }

    private fun isMessageLiked(messageId: String): Boolean {
        return preferences.getBoolean(getLikeKey(messageId), false)
    }

    fun addMessage(message: Message) {
        val existingMessages = getUserMessages(message.chatId).toMutableList()
        existingMessages.add(message)
        saveUserMessages(message.chatId, existingMessages)
    }

    private fun getUserMessages(chatId: String): List<Message> {
        val key = "chat_messages_$chatId"
        val json = messagesPrefs.getString(key, null) ?: return emptyList()
        val type = object : TypeToken<List<Message>>() {}.type
        val messages: List<Message> = gson.fromJson(json, type)

        return messages.map { message ->
            message.copy(
                likesCount = if (isMessageLiked(message.id)) 1 else 0,
                isLikedByMe = isMessageLiked(message.id)
            )
        }
    }

    private fun saveUserMessages(chatId: String, messages: List<Message>) {
        val key = "chat_messages_$chatId"
        val json = gson.toJson(messages)
        messagesPrefs.edit { putString(key, json) }
    }

    fun createApiChat(feedItem: com.example.messengerapp.data.model.FeedItem) {
        val chatId = "api_${feedItem.authorId}"

        val initialMessage = Message(
            id = "api_${feedItem.authorId}_initial",
            chatId = chatId,
            senderId = feedItem.authorId.toString(),
            senderName = feedItem.title,
            senderAvatar = "",
            text = feedItem.body,
            timestamp = feedItem.timestamp,
            isFromMe = false,
            isRead = false,
            likesCount = 0,
            isLikedByMe = false
        )

        val key = "api_chat_initial_$chatId"
        val json = gson.toJson(initialMessage)
        messagesPrefs.edit { putString(key, json) }
    }

    private fun getApiChatInitialMessage(chatId: String): List<Message> {
        val key = "api_chat_initial_$chatId"
        val json = messagesPrefs.getString(key, null) ?: return emptyList()

        return try {
            val initialMessage = gson.fromJson(json, Message::class.java)
            val messageWithCurrentLikes = initialMessage.copy(
                likesCount = if (isMessageLiked(initialMessage.id)) 1 else 0,
                isLikedByMe = isMessageLiked(initialMessage.id)
            )
            listOf(messageWithCurrentLikes)
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun getMessages(chatId: String): List<Message> {
        val baseTime = System.currentTimeMillis() - (7 * 24 * 60 * 60 * 1000L)

        val hardcodedMessages = when {
            chatId.startsWith("api_") -> {
                getApiChatInitialMessage(chatId)
            }
            chatId == "1" -> listOf(
                Message(
                    id = "1_1",
                    chatId = chatId,
                    senderId = "user1",
                    senderName = userService.getSenderName("user1", chatId),
                    senderAvatar = "",
                    text = "Приехал, жду у подъезда",
                    timestamp = baseTime - 600000,
                    isFromMe = false,
                    likesCount = if (isMessageLiked("1_1")) 1 else 0,
                    isLikedByMe = isMessageLiked("1_1")
                ),
                Message(
                    id = "1_2",
                    chatId = chatId,
                    senderId = "me",
                    senderName = userService.getSenderName("me", chatId),
                    senderAvatar = "",
                    text = "Выхожу, 2 минуты",
                    timestamp = baseTime - 540000,
                    isFromMe = true,
                    likesCount = if (isMessageLiked("1_2")) 1 else 0,
                    isLikedByMe = isMessageLiked("1_2")
                ),
                Message(
                    id = "1_3",
                    chatId = chatId,
                    senderId = "user1",
                    senderName = userService.getSenderName("user1", chatId),
                    senderAvatar = "",
                    text = "Жду вас у парадной",
                    timestamp = baseTime - 300000,
                    isFromMe = false,
                    likesCount = if (isMessageLiked("1_3")) 1 else 0,
                    isLikedByMe = isMessageLiked("1_3")
                )
            )

            chatId == "2" -> listOf(
                Message(
                    id = "2_1",
                    chatId = chatId,
                    senderId = "me",
                    senderName = userService.getSenderName("me", chatId),
                    senderAvatar = "",
                    text = "Добрый день! Хотел узнать статус по заявке",
                    timestamp = baseTime - 7200000,
                    isFromMe = true,
                    likesCount = if (isMessageLiked("2_1")) 1 else 0,
                    isLikedByMe = isMessageLiked("2_1")
                ),
                Message(
                    id = "2_2",
                    chatId = chatId,
                    senderId = "user2",
                    senderName = userService.getSenderName("user2", chatId),
                    senderAvatar = "",
                    text = "Здравствуйте! Пока рассматриваем кандидатов",
                    timestamp = baseTime - 7000000,
                    isFromMe = false,
                    likesCount = if (isMessageLiked("2_2")) 1 else 0,
                    isLikedByMe = isMessageLiked("2_2")
                ),
                Message(
                    id = "2_3",
                    chatId = chatId,
                    senderId = "user2",
                    senderName = userService.getSenderName("user2", chatId),
                    senderAvatar = "",
                    text = "Отказ, решили продолжить с другим кандидатою",
                    timestamp = baseTime - 3600000,
                    isFromMe = false,
                    likesCount = if (isMessageLiked("2_3")) 1 else 0,
                    isLikedByMe = isMessageLiked("2_3")
                )
            )

            chatId == "3" -> listOf(
                Message(
                    id = "3_1",
                    chatId = chatId,
                    senderId = "user3",
                    senderName = userService.getSenderName("user3", chatId),
                    senderAvatar = "",
                    text = "Как дела?",
                    timestamp = baseTime - 14400000,
                    isFromMe = false,
                    likesCount = if (isMessageLiked("3_1")) 1 else 0,
                    isLikedByMe = isMessageLiked("3_1")
                ),
                Message(
                    id = "3_2",
                    chatId = chatId,
                    senderId = "me",
                    senderName = userService.getSenderName("me", chatId),
                    senderAvatar = "",
                    text = "Да норм, работаю",
                    timestamp = baseTime - 14300000,
                    isFromMe = true,
                    likesCount = if (isMessageLiked("3_2")) 1 else 0,
                    isLikedByMe = isMessageLiked("3_2")
                ),
                Message(
                    id = "3_3",
                    chatId = chatId,
                    senderId = "user3",
                    senderName = userService.getSenderName("user3", chatId),
                    senderAvatar = "",
                    text = "Ну давай раскумаримся",
                    timestamp = baseTime - 7200000,
                    isFromMe = false,
                    likesCount = if (isMessageLiked("3_3")) 1 else 0,
                    isLikedByMe = isMessageLiked("3_3")
                )
            )

            chatId == "4" -> listOf(
                Message(
                    id = "4_1",
                    chatId = chatId,
                    senderId = "me",
                    senderName = userService.getSenderName("me", chatId),
                    senderAvatar = "",
                    text = "Привет! Как дела?",
                    timestamp = baseTime - 172800000,
                    isFromMe = true,
                    likesCount = if (isMessageLiked("4_1")) 1 else 0,
                    isLikedByMe = isMessageLiked("4_1")
                ),
                Message(
                    id = "4_2",
                    chatId = chatId,
                    senderId = "user4",
                    senderName = userService.getSenderName("user4", chatId),
                    senderAvatar = "",
                    text = "Да прсоснулся я давно",
                    timestamp = baseTime - 86400000,
                    isFromMe = false,
                    likesCount = if (isMessageLiked("4_2")) 1 else 0,
                    isLikedByMe = isMessageLiked("4_2")
                )
            )

            chatId == "5" -> listOf(
                Message(
                    id = "5_1",
                    chatId = chatId,
                    senderId = "user5",
                    senderName = userService.getSenderName("user5", chatId),
                    senderAvatar = "",
                    text = "С днем рождения",
                    timestamp = baseTime - 172800000,
                    isFromMe = false,
                    likesCount = if (isMessageLiked("5_1")) 1 else 0,
                    isLikedByMe = isMessageLiked("5_1")
                ),
                Message(
                    id = "5_2",
                    chatId = chatId,
                    senderId = "me",
                    senderName = userService.getSenderName("me", chatId),
                    senderAvatar = "",
                    text = "Спасибо большое! 😊",
                    timestamp = baseTime - 172700000,
                    isFromMe = true,
                    likesCount = if (isMessageLiked("5_2")) 1 else 0,
                    isLikedByMe = isMessageLiked("5_2")
                ),
                Message(
                    id = "5_3",
                    chatId = chatId,
                    senderId = "user5",
                    senderName = userService.getSenderName("user5", chatId),
                    senderAvatar = "",
                    text = "Как отметил?",
                    timestamp = baseTime - 172600000,
                    isFromMe = false,
                    likesCount = if (isMessageLiked("5_3")) 1 else 0,
                    isLikedByMe = isMessageLiked("5_3")
                )
            )

            else -> listOf(
                Message(
                    id = "default_1",
                    chatId = chatId,
                    senderId = "other",
                    senderName = userService.getSenderName("other", chatId),
                    senderAvatar = "",
                    text = "Hello! 👋",
                    timestamp = baseTime - 3600000,
                    isFromMe = false,
                    likesCount = if (isMessageLiked("default_1")) 1 else 0,
                    isLikedByMe = isMessageLiked("default_1")
                ),
                Message(
                    id = "default_2",
                    chatId = chatId,
                    senderId = "me",
                    senderName = userService.getSenderName("me", chatId),
                    senderAvatar = "",
                    text = "Hi there!",
                    timestamp = baseTime - 3540000,
                    isFromMe = true,
                    likesCount = if (isMessageLiked("default_2")) 1 else 0,
                    isLikedByMe = isMessageLiked("default_2")
                )
            )
        }

        val userMessages = getUserMessages(chatId)
        val allMessages = (hardcodedMessages + userMessages).sortedBy { it.timestamp }

        return allMessages
    }
}
package com.example.messengerapp.service

import android.content.Context
import com.example.messengerapp.data.repository.ChatsRepository
import com.example.messengerapp.utils.PreferencesManager

class UserService(context: Context) {

    private val preferencesManager = PreferencesManager(context)
    private val chatsRepository = ChatsRepository()


    fun getCurrentUserName(): String {
        return preferencesManager.getUserName()
    }

    fun getChatPartnerName(chatId: String): String {
        val chats = chatsRepository.getChats()
        val chat = chats.find { it.id == chatId }
        return chat?.user?.name ?: "Unknown User"
    }

    fun getSenderName(senderId: String, chatId: String): String {
        return if (senderId == "me") {
            getCurrentUserName()
        } else {
            getChatPartnerName(chatId)
        }
    }
}
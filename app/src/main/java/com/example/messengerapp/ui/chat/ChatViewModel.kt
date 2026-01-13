package com.example.messengerapp.ui.chat

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.messengerapp.data.model.Message
import com.example.messengerapp.data.repository.MessagesRepository
import com.example.messengerapp.utils.PreferencesManager

class ChatViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = MessagesRepository(application)
    private val preferencesManager = PreferencesManager(application)

    private val _messages = MutableLiveData<List<Message>>()
    val messages: LiveData<List<Message>> = _messages


    fun loadMessages(chatId: String) {
        _messages.value = repository.getMessages(chatId)
    }

    fun toggleMessageLike(message: Message) {
        repository.toggleLike(message.id)

        val chatId = message.chatId
        loadMessages(chatId)
    }

    fun sendMessage(chatId: String, text: String) {
        val currentMessages = _messages.value?.toMutableList() ?: mutableListOf()

        val newMessage = Message(
            id = "msg_${System.currentTimeMillis()}",
            chatId = chatId,
            senderId = "me",
            senderName = preferencesManager.getUserName(),
            senderAvatar = "",
            text = text,
            timestamp = System.currentTimeMillis(),
            isFromMe = true,
            isRead = true,
            likesCount = 0,
            isLikedByMe = false
        )

        currentMessages.add(newMessage)
        _messages.value = currentMessages

        repository.addMessage(newMessage)
    }
}
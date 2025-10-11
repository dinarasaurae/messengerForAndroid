package com.example.messengerapp.ui.chat

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.messengerapp.data.model.Message
import com.example.messengerapp.data.repository.MessagesRepository

class ChatViewModel : ViewModel() {

    private val repository = MessagesRepository()

    private val _messages = MutableLiveData<List<Message>>()
    val messages: LiveData<List<Message>> = _messages

    fun loadMessages(chatId: String) {
        _messages.value = repository.getMessages(chatId)
    }


}
package com.example.messengerapp.ui.chats

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.messengerapp.data.model.Chat
import com.example.messengerapp.data.repository.ChatsRepository

class ChatsViewModel : ViewModel() {

    private val repository = ChatsRepository()

    private val _chats = MutableLiveData<List<Chat>>()
    val chats: LiveData<List<Chat>> = _chats

    init {
        loadChats()
    }

    private fun loadChats() {
        _chats.value = repository.getChats()
    }
}
package com.example.messengerapp.ui.feed

import android.app.Application
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.messengerapp.data.database.AppDatabase
import com.example.messengerapp.data.model.FeedItem
import com.example.messengerapp.data.repository.ChatsRepository
import com.example.messengerapp.data.repository.MessageRepository
import com.example.messengerapp.data.repository.UnifiedFeedRepository
import com.example.messengerapp.service.SyncTrackingService
import kotlinx.coroutines.launch

class FeedViewModel(application: Application) : AndroidViewModel(application) {

    private val tag = "FeedViewModel"

    private val database = AppDatabase.getDatabase(application)
    private val messageRepository = MessageRepository(
        database.apiMessageDao(),
        application
    )
    private val unifiedRepository = UnifiedFeedRepository(
        database.feedItemDao(),
        ChatsRepository(),
        application,
        database.apiMessageDao()
    )

    val feedItems: LiveData<List<FeedItem>> =
        unifiedRepository.allFeedItems.asLiveData()

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    init {
        Log.d(tag, "ViewModel initialized")
        loadInitialData()
    }

    private fun loadInitialData() {
        viewModelScope.launch {
            try {
                Log.d(tag, "Loading initial data")
                unifiedRepository.loadLocalChats()

                if (isNetworkAvailable()) {
                    Log.d(tag, "Network available, loading API data automatically")
                    loadInitialMessages()
                } else {
                    Log.d(tag, "No network, showing cached data only")
                }

                Log.d(tag, "Initial data loaded")
            } catch (e: Exception) {
                Log.e(tag, "Error loading initial data", e)
                _error.value = "Failed to load data: ${e.message}"
            }
        }
    }

    private fun isNetworkAvailable(): Boolean {
        return try {
            val context = getApplication<Application>()
            val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            val network = connectivityManager?.activeNetwork
            val activeNetwork = connectivityManager?.getNetworkCapabilities(network)

            activeNetwork?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true
        } catch (e: Exception) {
            false
        }
    }

    private fun loadInitialMessages() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            try {
                Log.d(tag, "Loading initial messages")

                val messageResult = messageRepository.refreshMessages(SyncTrackingService.SyncType.INITIAL_LOAD)
                when (messageResult) {
                    is MessageRepository.Result.Success -> {
                        Log.d(tag, "Successfully loaded initial messages")

                        val feedResult = unifiedRepository.refreshApiPosts()
                        if (feedResult.isFailure) {
                            val errorMsg = feedResult.exceptionOrNull()?.message ?: "Unknown error"
                            Log.e(tag, "Failed to refresh unified feed: $errorMsg")
                            _error.value = errorMsg
                        }
                    }
                    is MessageRepository.Result.Error -> {
                        Log.e(tag, "Failed to load initial messages: ${messageResult.message}")
                        _error.value = messageResult.message
                    }
                    else -> {
                        Log.d(tag, "Loading initial messages...")
                    }
                }
            } catch (e: Exception) {
                Log.e(tag, "Error loading initial messages", e)
                _error.value = "Error: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun refreshFeed() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            try {
                Log.d(tag, "Refreshing feed")

                val messageResult = messageRepository.refreshMessages(SyncTrackingService.SyncType.PULL_TO_REFRESH)
                when (messageResult) {
                    is MessageRepository.Result.Success -> {
                        Log.d(tag, "Successfully refreshed messages")

                        val feedResult = unifiedRepository.refreshApiPosts()
                        if (feedResult.isFailure) {
                            val errorMsg = feedResult.exceptionOrNull()?.message ?: "Unknown error"
                            Log.e(tag, "Failed to refresh unified feed: $errorMsg")
                            _error.value = errorMsg
                        }
                    }
                    is MessageRepository.Result.Error -> {
                        Log.e(tag, "Failed to refresh messages: ${messageResult.message}")
                        _error.value = messageResult.message
                    }
                    else -> {
                        Log.d(tag, "Loading messages...")
                    }
                }
            } catch (e: Exception) {
                Log.e(tag, "Error refreshing feed", e)
                _error.value = "Error: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun manualRefresh() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            try {
                Log.d(tag, "Manual refresh triggered")

                val messageResult = messageRepository.manualRefresh()
                when (messageResult) {
                    is MessageRepository.Result.Success -> {
                        Log.d(tag, "Successfully loaded ${messageResult.data.size} new messages")

                        val feedResult = unifiedRepository.refreshApiPosts()
                        if (feedResult.isFailure) {
                            val errorMsg = feedResult.exceptionOrNull()?.message ?: "Unknown error"
                            Log.e(tag, "Failed to refresh unified feed: $errorMsg")
                            _error.value = errorMsg
                        }
                    }
                    is MessageRepository.Result.Error -> {
                        Log.e(tag, "Failed to manual refresh: ${messageResult.message}")
                        _error.value = messageResult.message
                    }
                    else -> {
                        Log.d(tag, "Loading new messages...")
                    }
                }
            } catch (e: Exception) {
                Log.e(tag, "Error in manual refresh", e)
                _error.value = "Error: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        Log.d(tag, "ViewModel cleared")
    }
}
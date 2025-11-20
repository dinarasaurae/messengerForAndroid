package com.example.messengerapp.ui.profile

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.messengerapp.data.model.UserProfile
import com.example.messengerapp.utils.PreferencesManager

class ProfileViewModel(application: Application) : AndroidViewModel(application) {

    private val TAG = "ProfileViewModelLifecycle"

    private val preferencesManager = PreferencesManager(application.applicationContext)

    private val _userProfile = MutableLiveData<UserProfile>()
    val userProfile: LiveData<UserProfile> = _userProfile

    private val _userName = MutableLiveData<String>()
    val userName: LiveData<String> = _userName

    private val _userStatus = MutableLiveData<String>()
    val userStatus: LiveData<String> = _userStatus

    init {
        Log.d(TAG, "ViewModel initialized")
        loadUserProfile()
    }

    private fun loadUserProfile() {
        val name = preferencesManager.getUserName()
        val status = preferencesManager.getUserStatus()

        _userName.value = name
        _userStatus.value = status
        _userProfile.value = UserProfile(name, status)

        Log.d(TAG, "User profile loaded: name=$name, status=$status")
    }

    fun updateUserName(name: String) {
        Log.d(TAG, "Updating user name to: $name")
        _userName.value = name
        preferencesManager.saveUserName(name)
        updateProfile()
    }

    fun updateUserStatus(status: String) {
        Log.d(TAG, "Updating user status to: $status")
        _userStatus.value = status
        preferencesManager.saveUserStatus(status)
        updateProfile()
    }

    private fun updateProfile() {
        val currentName = _userName.value ?: preferencesManager.getUserName()
        val currentStatus = _userStatus.value ?: preferencesManager.getUserStatus()
        _userProfile.value = UserProfile(currentName, currentStatus)
        Log.d(TAG, "Profile updated: name=$currentName, status=$currentStatus")
    }

    override fun onCleared() {
        super.onCleared()
        Log.d(TAG, "ViewModel cleared")
    }
}
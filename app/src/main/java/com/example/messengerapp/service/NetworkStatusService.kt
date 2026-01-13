package com.example.messengerapp.service

import android.content.BroadcastReceiver
import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData

class NetworkStatusService(private val context: Context) {
    companion object {
        private const val TAG = "NetworkStatusService"
    }

    private val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    private val _isOnline = MutableLiveData<Boolean>()
    val isOnline: LiveData<Boolean> = _isOnline

    private var networkCallback: ConnectivityManager.NetworkCallback? = null
    private var networkReceiver: BroadcastReceiver? = null

    init {
        _isOnline.value = isCurrentlyOnline()
        startNetworkMonitoring()
    }

    private fun startNetworkMonitoring() {

        val networkRequest = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .addCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
            .build()

        networkCallback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                Log.d(TAG, "Network available")
                _isOnline.postValue(true)
                onNetworkStatusChanged(true)
            }

            override fun onLost(network: Network) {
                Log.d(TAG, "Network lost")
                _isOnline.postValue(false)
                onNetworkStatusChanged(false)
            }

            override fun onCapabilitiesChanged(network: Network, capabilities: NetworkCapabilities) {
                val hasInternet = capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
                Log.d(TAG, "Network capabilities changed: hasInternet=$hasInternet")
                _isOnline.postValue(hasInternet)
                onNetworkStatusChanged(hasInternet)
            }
        }

        connectivityManager.registerNetworkCallback(networkRequest, networkCallback!!)

        Log.d(TAG, "Network monitoring started")
    }

    private fun onNetworkStatusChanged(isOnline: Boolean) {
        if (isOnline) {
            Log.d(TAG, "Device came online - sync disabled for now")
        } else {
            Log.d(TAG, "Device went offline")
        }
    }

    private fun isCurrentlyOnline(): Boolean {
        return try {
            val network = connectivityManager.activeNetwork
            val capabilities = connectivityManager.getNetworkCapabilities(network)
            capabilities?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) ?: false
        } catch (e: Exception) {
            Log.e(TAG, "Error checking network status", e)
            false
        }
    }

    fun destroy() {
        try {
            networkCallback?.let {
                connectivityManager.unregisterNetworkCallback(it)
            }
            networkReceiver?.let {
                context.unregisterReceiver(it)
            }
            Log.d(TAG, "Network monitoring stopped")
        } catch (e: Exception) {
            Log.e(TAG, "Error stopping network monitoring", e)
        }
    }
}
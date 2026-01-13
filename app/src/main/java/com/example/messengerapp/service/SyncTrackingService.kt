package com.example.messengerapp.service

import android.content.Context
import android.util.Log
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow

class SyncTrackingService private constructor() {

    private val TAG = "SyncTrackingService"

    private val _syncEvents = MutableSharedFlow<SyncEvent>()
    val syncEvents: SharedFlow<SyncEvent> = _syncEvents

    data class SyncEvent(
        val newMessagesCount: Int,
        val syncType: SyncType
    )

    enum class SyncType {
        INITIAL_LOAD,
        MANUAL_REFRESH,
        BACKGROUND_SYNC,
        PULL_TO_REFRESH
    }

    companion object {
        @Volatile
        private var INSTANCE: SyncTrackingService? = null

        fun getInstance(): SyncTrackingService {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: SyncTrackingService().also { INSTANCE = it }
            }
        }
    }

    suspend fun trackMessageSync(
        newMessages: List<Any>,
        syncType: SyncType,
        context: Context
    ) {
        val newCount = newMessages.size
        Log.d(TAG, "Tracked $newCount new messages from ${syncType.name}")

        _syncEvents.emit(SyncEvent(newCount, syncType))

        if (newCount > 0) {
            NotificationService.showSyncNotification(
                context,
                newCount,
                getSyncDescription(syncType)
            )
        }
    }

    private fun getSyncDescription(syncType: SyncType): String {
        return when (syncType) {
            SyncType.INITIAL_LOAD -> "Начальная загрузка"
            SyncType.MANUAL_REFRESH -> "Обновление по запросу"
            SyncType.BACKGROUND_SYNC -> "Фоновая синхронизация"
            SyncType.PULL_TO_REFRESH -> "Обновление свайпом"
        }
    }
}
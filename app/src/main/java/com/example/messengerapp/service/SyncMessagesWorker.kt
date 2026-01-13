package com.example.messengerapp.service

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.messengerapp.data.database.AppDatabase
import com.example.messengerapp.data.repository.MessageRepository

class SyncMessagesWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    private val TAG = "SyncMessagesWorker"

    override suspend fun doWork(): Result {
        Log.d(TAG, "Background sync started")

        return try {
            val database = AppDatabase.getDatabase(applicationContext)
            val messageRepository = MessageRepository(
                database.apiMessageDao(),
                applicationContext
            )

            Log.d(TAG, "Syncing messages from API...")

            val existingMessages = database.apiMessageDao().getMessageIdsSync()
            val initialCount = existingMessages.size

            val syncResult = messageRepository.refreshMessages(SyncTrackingService.SyncType.BACKGROUND_SYNC)
            when (syncResult) {
                is MessageRepository.Result.Success -> {
                    val newCount = database.apiMessageDao().getMessagesCount()
                    val actualNewMessages = maxOf(0, newCount - initialCount)

                    Log.d(TAG, "Background sync completed: $actualNewMessages new messages")

                    Result.success()
                }
                is MessageRepository.Result.Error -> {
                    Log.e(TAG, "Background sync failed: ${syncResult.message}")
                    Result.retry()
                }
                else -> {
                    Log.d(TAG, "Background sync loading...")
                    Result.success()
                }
            }

        } catch (exception: Exception) {
            Log.e(TAG, "Background sync failed", exception)
            Result.retry()
        }
    }
}
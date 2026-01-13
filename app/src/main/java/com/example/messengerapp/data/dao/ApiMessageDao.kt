package com.example.messengerapp.data.dao

import androidx.room.*
import com.example.messengerapp.data.model.ApiMessage
import kotlinx.coroutines.flow.Flow

@Dao
interface ApiMessageDao {

    @Query("SELECT * FROM api_messages ORDER BY timestamp DESC")
    fun getAllMessages(): Flow<List<ApiMessage>>

    @Query("SELECT * FROM api_messages ORDER BY timestamp DESC")
    suspend fun getAllMessagesSync(): List<ApiMessage>

    @Query("SELECT * FROM api_messages WHERE id = :id")
    suspend fun getMessageById(id: Int): ApiMessage?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessages(messages: List<ApiMessage>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ApiMessage)

    @Update
    suspend fun updateMessage(message: ApiMessage)

    @Delete
    suspend fun deleteMessage(message: ApiMessage)

    @Query("DELETE FROM api_messages")
    suspend fun deleteAllMessages()

    @Query("SELECT COUNT(*) FROM api_messages")
    suspend fun getMessagesCount(): Int

    @Query("UPDATE api_messages SET likes = :likes, isLikedByMe = :isLikedByMe WHERE id = :messageId")
    suspend fun updateMessageLikes(messageId: Int, likes: Int, isLikedByMe: Boolean)

    @Query("SELECT id FROM api_messages")
    suspend fun getMessageIdsSync(): List<Int>
}
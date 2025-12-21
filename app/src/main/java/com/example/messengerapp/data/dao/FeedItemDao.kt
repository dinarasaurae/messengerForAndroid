package com.example.messengerapp.data.dao

import androidx.room.*
import com.example.messengerapp.data.model.FeedItem
import kotlinx.coroutines.flow.Flow

@Dao
interface FeedItemDao {

    @Query("SELECT * FROM feed_items ORDER BY timestamp DESC")
    fun getAllFeedItems(): Flow<List<FeedItem>>

    @Query("SELECT * FROM feed_items WHERE type = 'LOCAL_CHAT' ORDER BY timestamp DESC")
    fun getLocalChats(): Flow<List<FeedItem>>

    @Query("SELECT * FROM feed_items WHERE type = 'API_POST' ORDER BY timestamp DESC")
    fun getApiPosts(): Flow<List<FeedItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFeedItem(item: FeedItem)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFeedItems(items: List<FeedItem>)

    @Query("DELETE FROM feed_items WHERE type = 'API_POST'")
    suspend fun deleteApiPosts()

    @Query("DELETE FROM feed_items")
    suspend fun deleteAll()

    @Query("SELECT COUNT(*) FROM feed_items")
    suspend fun getFeedItemsCount(): Int
}
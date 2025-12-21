package com.example.messengerapp.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "feed_items")
data class FeedItem(
    @PrimaryKey val id: String,
    val type: FeedItemType,
    val title: String,
    val body: String,
    val authorId: Int?,
    val timestamp: Long,
    val source: FeedSource,
    val chatId: String? = null,
    val unreadCount: Int = 0
)

enum class FeedItemType {
    API_POST,
    LOCAL_CHAT
}

enum class FeedSource {
    API,
    LOCAL,
    SYNCED
}
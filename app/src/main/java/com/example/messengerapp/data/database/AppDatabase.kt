package com.example.messengerapp.data.database

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import android.content.Context
import com.example.messengerapp.data.dao.ApiMessageDao
import com.example.messengerapp.data.dao.FeedItemDao
import com.example.messengerapp.data.model.ApiMessage
import com.example.messengerapp.data.model.FeedItem

@Database(
    entities = [ApiMessage::class, FeedItem::class],
    version = 6,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun apiMessageDao(): ApiMessageDao
    abstract fun feedItemDao(): FeedItemDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null
        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {

                db.execSQL(
                    """CREATE TABLE api_messages_new (
                        id INTEGER NOT NULL PRIMARY KEY,
                        title TEXT NOT NULL,
                        body TEXT NOT NULL,
                        userId INTEGER NOT NULL,
                        timestamp INTEGER NOT NULL,
                        tags TEXT NOT NULL DEFAULT '',
                        likes INTEGER NOT NULL DEFAULT 0,
                        dislikes INTEGER NOT NULL DEFAULT 0,
                        views INTEGER NOT NULL DEFAULT 0
                    )"""
                )

                db.execSQL(
                    """INSERT INTO api_messages_new (id, title, body, userId, timestamp, tags, likes, dislikes, views)
                       SELECT id,
                              COALESCE(userFullName, username, 'Unknown User') as title,
                              body,
                              userId,
                              timestamp,
                              '' as tags,
                              0 as likes,
                              0 as dislikes,
                              0 as views
                       FROM api_messages"""
                )

                db.execSQL("DROP TABLE api_messages")

                db.execSQL("ALTER TABLE api_messages_new RENAME TO api_messages")
            }
        }

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """CREATE TABLE api_messages_new (
                        id INTEGER NOT NULL PRIMARY KEY,
                        chatId TEXT NOT NULL,
                        senderId TEXT NOT NULL,
                        text TEXT NOT NULL,
                        timestamp INTEGER NOT NULL,
                        isRead INTEGER NOT NULL DEFAULT 0,
                        isFromMe INTEGER NOT NULL DEFAULT 0,
                        likes INTEGER NOT NULL DEFAULT 0,
                        senderName TEXT NOT NULL,
                        senderUsername TEXT NOT NULL
                    )"""
                )

                db.execSQL("DROP TABLE api_messages")
                db.execSQL("ALTER TABLE api_messages_new RENAME TO api_messages")
            }
        }

        private val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE api_messages ADD COLUMN isLikedByMe INTEGER NOT NULL DEFAULT 0"
                )
            }
        }

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "messenger_database"
                )
                .addMigrations(MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6)
                .fallbackToDestructiveMigration()
                .build()

                INSTANCE = instance
                instance
            }
        }
    }
}
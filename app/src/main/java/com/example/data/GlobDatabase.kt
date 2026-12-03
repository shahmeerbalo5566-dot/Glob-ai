package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ChatSessionEntity::class,
        ChatMessageEntity::class,
        NoteEntity::class,
        EventEntity::class,
        LearningTaskEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class GlobDatabase : RoomDatabase() {
    abstract fun chatDao(): ChatDao
    abstract fun noteDao(): NoteDao
    abstract fun eventDao(): EventDao
    abstract fun learningDao(): LearningDao

    companion object {
        @Volatile
        private var INSTANCE: GlobDatabase? = null

        fun getInstance(context: Context): GlobDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    GlobDatabase::class.java,
                    "glob_ai_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}

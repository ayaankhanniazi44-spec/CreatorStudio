package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [ApiKeyProfileEntity::class, GeneratedContentEntity::class],
    version = 1,
    exportSchema = false
)
abstract class CreatorDatabase : RoomDatabase() {
    abstract fun apiKeyDao(): ApiKeyDao
    abstract fun generatedContentDao(): GeneratedContentDao

    companion object {
        @Volatile
        private var INSTANCE: CreatorDatabase? = null

        fun getInstance(context: Context): CreatorDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    CreatorDatabase::class.java,
                    "creator_studio_vault.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}

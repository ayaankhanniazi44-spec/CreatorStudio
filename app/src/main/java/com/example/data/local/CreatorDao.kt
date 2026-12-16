package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ApiKeyDao {
    @Query("SELECT * FROM api_key_profiles ORDER BY isActive DESC, createdAt DESC")
    fun observeAllKeys(): Flow<List<ApiKeyProfileEntity>>

    @Query("SELECT * FROM api_key_profiles ORDER BY isActive DESC, createdAt DESC")
    suspend fun getAllKeysOnce(): List<ApiKeyProfileEntity>

    @Query("SELECT * FROM api_key_profiles WHERE isActive = 1 LIMIT 1")
    fun observeActiveKey(): Flow<ApiKeyProfileEntity?>

    @Query("SELECT * FROM api_key_profiles WHERE isActive = 1 LIMIT 1")
    suspend fun getActiveKeyOnce(): ApiKeyProfileEntity?

    @Query("SELECT * FROM api_key_profiles WHERE id = :id LIMIT 1")
    suspend fun getKeyById(id: Long): ApiKeyProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertKey(entity: ApiKeyProfileEntity): Long

    @Update
    suspend fun updateKey(entity: ApiKeyProfileEntity)

    @Query("DELETE FROM api_key_profiles WHERE id = :id")
    suspend fun deleteKeyById(id: Long)

    @Query("UPDATE api_key_profiles SET isActive = 0")
    suspend fun clearAllActive()

    @Query("UPDATE api_key_profiles SET isActive = 1 WHERE id = :id")
    suspend fun markActive(id: Long)

    @Transaction
    suspend fun switchActiveKey(id: Long) {
        clearAllActive()
        markActive(id)
    }

    @Query(
        "UPDATE api_key_profiles SET status = :status, statusDetail = :detail, " +
            "lastLatencyMs = :latencyMs, lastTestedAt = :testedAt WHERE id = :id"
    )
    suspend fun updateHealth(
        id: Long,
        status: String,
        detail: String,
        latencyMs: Long,
        testedAt: Long
    )

    @Query("UPDATE api_key_profiles SET requestCount = requestCount + 1 WHERE id = :id")
    suspend fun incrementRequestCount(id: Long)
}

@Dao
interface GeneratedContentDao {
    @Query("SELECT * FROM generated_contents ORDER BY createdAt DESC")
    fun observeAllContent(): Flow<List<GeneratedContentEntity>>

    @Query("SELECT * FROM generated_contents ORDER BY createdAt DESC")
    suspend fun getAllContentOnce(): List<GeneratedContentEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContent(item: GeneratedContentEntity): Long

    @Update
    suspend fun updateContent(item: GeneratedContentEntity)

    @Query("UPDATE generated_contents SET isFavorite = :favorite WHERE id = :id")
    suspend fun setFavorite(id: Long, favorite: Boolean)

    @Query("UPDATE generated_contents SET isSavedProject = :saved WHERE id = :id")
    suspend fun setSavedProject(id: Long, saved: Boolean)

    @Query("DELETE FROM generated_contents WHERE id = :id")
    suspend fun deleteById(id: Long)
}

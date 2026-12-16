package com.example.data

import com.example.data.local.ApiKeyDao
import com.example.data.local.ApiKeyProfileEntity
import com.example.data.local.GeneratedContentDao
import com.example.data.local.GeneratedContentEntity
import com.example.data.model.KeyHealthStatus
import com.example.data.model.ProviderType
import com.example.security.CryptoVault
import kotlinx.coroutines.flow.Flow

class CreatorRepository(
    private val apiKeyDao: ApiKeyDao,
    private val contentDao: GeneratedContentDao
) {
    val allKeys: Flow<List<ApiKeyProfileEntity>> = apiKeyDao.observeAllKeys()
    val activeKey: Flow<ApiKeyProfileEntity?> = apiKeyDao.observeActiveKey()
    val allContent: Flow<List<GeneratedContentEntity>> = contentDao.observeAllContent()

    suspend fun getAllKeysOnce(): List<ApiKeyProfileEntity> = apiKeyDao.getAllKeysOnce()

    suspend fun getActiveKeyOnce(): ApiKeyProfileEntity? = apiKeyDao.getActiveKeyOnce()

    suspend fun saveNewKey(
        label: String,
        providerType: ProviderType,
        rawApiKey: String,
        baseUrl: String,
        selectedModel: String,
        makeActive: Boolean
    ): Long {
        val encrypted = CryptoVault.encrypt(rawApiKey)
        val existingCount = apiKeyDao.getAllKeysOnce().size
        val shouldActivate = makeActive || existingCount == 0
        if (shouldActivate) {
            apiKeyDao.clearAllActive()
        }
        val entity = ApiKeyProfileEntity(
            label = label.trim().ifBlank { "${providerType.displayName} Free Key" },
            providerId = providerType.name,
            encryptedKey = encrypted.ciphertextBase64,
            iv = encrypted.ivBase64,
            maskedKey = encrypted.maskedPreview,
            baseUrl = baseUrl.trim().trimEnd('/').ifBlank { providerType.defaultBaseUrl },
            selectedModel = selectedModel.trim().ifBlank { providerType.defaultModel },
            isActive = shouldActivate,
            isFreeTier = providerType != ProviderType.CUSTOM,
            status = KeyHealthStatus.UNTESTED.name,
            statusDetail = "Saved securely in Android Keystore. Tap Test to verify."
        )
        return apiKeyDao.insertKey(entity)
    }

    suspend fun updateExistingKey(
        existing: ApiKeyProfileEntity,
        label: String,
        rawApiKeyOrNull: String?,
        baseUrl: String,
        selectedModel: String,
        makeActive: Boolean
    ) {
        val encrypted = if (!rawApiKeyOrNull.isNullOrBlank()) {
            CryptoVault.encrypt(rawApiKeyOrNull)
        } else {
            null
        }
        if (makeActive) {
            apiKeyDao.clearAllActive()
        }
        val updated = existing.copy(
            label = label.trim().ifBlank { existing.label },
            encryptedKey = encrypted?.ciphertextBase64 ?: existing.encryptedKey,
            iv = encrypted?.ivBase64 ?: existing.iv,
            maskedKey = encrypted?.maskedPreview ?: existing.maskedKey,
            baseUrl = baseUrl.trim().trimEnd('/').ifBlank { existing.baseUrl },
            selectedModel = selectedModel.trim().ifBlank { existing.selectedModel },
            isActive = if (makeActive) true else existing.isActive,
            status = if (encrypted != null) KeyHealthStatus.UNTESTED.name else existing.status,
            statusDetail = if (encrypted != null) "Key updated. Tap Test to verify." else existing.statusDetail
        )
        apiKeyDao.updateKey(updated)
    }

    suspend fun switchActiveKey(id: Long) {
        apiKeyDao.switchActiveKey(id)
    }

    suspend fun deleteKey(id: Long) {
        val target = apiKeyDao.getKeyById(id)
        apiKeyDao.deleteKeyById(id)
        if (target?.isActive == true) {
            val remaining = apiKeyDao.getAllKeysOnce().firstOrNull()
            if (remaining != null) {
                apiKeyDao.switchActiveKey(remaining.id)
            }
        }
    }

    fun decryptKey(profile: ApiKeyProfileEntity): String {
        return CryptoVault.decrypt(profile.encryptedKey, profile.iv)
    }

    suspend fun updateKeyHealth(
        id: Long,
        status: KeyHealthStatus,
        detail: String,
        latencyMs: Long
    ) {
        apiKeyDao.updateHealth(
            id = id,
            status = status.name,
            detail = detail,
            latencyMs = latencyMs,
            testedAt = System.currentTimeMillis()
        )
    }

    suspend fun incrementRequestCount(id: Long) {
        apiKeyDao.incrementRequestCount(id)
    }

    suspend fun saveGeneratedContent(entity: GeneratedContentEntity): Long {
        return contentDao.insertContent(entity)
    }

    suspend fun toggleFavorite(id: Long, favorite: Boolean) {
        contentDao.setFavorite(id, favorite)
    }

    suspend fun toggleSavedProject(id: Long, saved: Boolean) {
        contentDao.setSavedProject(id, saved)
    }

    suspend fun deleteContent(id: Long) {
        contentDao.deleteById(id)
    }

    suspend fun getAllContentOnce(): List<GeneratedContentEntity> = contentDao.getAllContentOnce()
}

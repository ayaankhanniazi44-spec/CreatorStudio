package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.model.KeyHealthStatus
import com.example.data.model.ProviderType

@Entity(tableName = "api_key_profiles")
data class ApiKeyProfileEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val label: String,
    val providerId: String,
    val encryptedKey: String,
    val iv: String,
    val maskedKey: String,
    val baseUrl: String,
    val selectedModel: String,
    val isActive: Boolean = false,
    val isFreeTier: Boolean = true,
    val status: String = KeyHealthStatus.UNTESTED.name,
    val statusDetail: String = "Tap Test to verify this key",
    val lastLatencyMs: Long = 0L,
    val requestCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val lastTestedAt: Long? = null
) {
    val providerType: ProviderType
        get() = ProviderType.fromId(providerId)

    val healthStatus: KeyHealthStatus
        get() = KeyHealthStatus.fromName(status)
}

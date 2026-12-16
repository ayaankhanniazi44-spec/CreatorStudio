package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "generated_contents")
data class GeneratedContentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val toolId: String,
    val toolName: String,
    val category: String,
    val promptSummary: String,
    val outputText: String,
    val language: String,
    val platform: String,
    val providerLabel: String,
    val modelUsed: String,
    val imagePath: String? = null,
    val isFavorite: Boolean = false,
    val isSavedProject: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

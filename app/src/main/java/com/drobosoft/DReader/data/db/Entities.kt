package com.drobosoft.DReader.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "translations")
data class CachedTranslation(
    @PrimaryKey val paragraphHash: String,
    val translation: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "explanations")
data class CachedExplanation(
    @PrimaryKey val termHash: String,
    val explanationJson: String,
    val timestamp: Long = System.currentTimeMillis()
)

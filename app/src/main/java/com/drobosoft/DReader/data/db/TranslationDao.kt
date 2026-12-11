package com.drobosoft.DReader.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface TranslationDao {
    @Query("SELECT * FROM translations WHERE paragraphHash = :hash")
    suspend fun getTranslation(hash: String): CachedTranslation?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTranslation(translation: CachedTranslation)

    @Query("SELECT * FROM explanations WHERE termHash = :hash")
    suspend fun getExplanation(hash: String): CachedExplanation?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExplanation(explanation: CachedExplanation)
    
    @Query("DELETE FROM translations")
    suspend fun clearTranslations()

    @Query("DELETE FROM explanations")
    suspend fun clearExplanations()
}

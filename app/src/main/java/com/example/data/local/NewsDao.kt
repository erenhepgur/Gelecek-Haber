package com.example.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface NewsDao {
    @Query("SELECT * FROM saved_news")
    fun getAllSavedNews(): Flow<List<NewsEntity>>

    @Query("SELECT * FROM saved_news WHERE isFavorite = 1")
    fun getFavoriteNews(): Flow<List<NewsEntity>>

    @Query("SELECT * FROM saved_news WHERE isSaved = 1")
    fun getSavedNews(): Flow<List<NewsEntity>>

    @Query("SELECT * FROM saved_news WHERE isRead = 1")
    fun getReadingHistory(): Flow<List<NewsEntity>>

    @Query("SELECT * FROM saved_news WHERE id = :id")
    suspend fun getNewsById(id: String): NewsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNews(news: NewsEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(newsList: List<NewsEntity>)

    @Update
    suspend fun updateNews(news: NewsEntity)

    @Query("DELETE FROM saved_news WHERE id = :id")
    suspend fun deleteNewsById(id: String)
}

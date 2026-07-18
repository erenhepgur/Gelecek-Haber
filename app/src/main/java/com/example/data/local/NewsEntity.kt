package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "saved_news")
data class NewsEntity(
    @PrimaryKey val id: String,
    val category: String,
    val title: String,
    val summary: String,
    val content: String,
    val imageUrl: String,
    val videoUrl: String?,
    val publishedAt: String,
    val author: String,
    val readingTime: Int,
    val viewCount: Int,
    val source: String,
    val isBreaking: Boolean,
    val isSaved: Boolean,
    val isFavorite: Boolean,
    val isRead: Boolean
)

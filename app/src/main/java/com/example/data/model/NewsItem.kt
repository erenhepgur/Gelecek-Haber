package com.example.data.model

data class NewsItem(
    val id: String,
    val category: String,
    val title: String,
    val summary: String,
    val content: String,
    val imageUrl: String,
    val videoUrl: String? = null,
    val publishedAt: String,
    val author: String,
    val readingTime: Int, // in minutes
    val viewCount: Int,
    val source: String,
    val isBreaking: Boolean = false,
    val isSaved: Boolean = false,
    val isFavorite: Boolean = false,
    val isRead: Boolean = false
)

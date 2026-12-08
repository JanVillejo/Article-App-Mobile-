package com.example.articleapp.data.local.models

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.articleapp.R

@Entity(tableName = "articles")
data class Article(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val category: String,
    val title: String,
    val author: String,
    val body: String,
    val createdAt: Long = System.currentTimeMillis(),
    val imageResId: Int = R.drawable.img_article_temp,
    val isUserCreated: Boolean = false,
    val imageUris: List<String> = emptyList(),
    val isFeatured: Boolean = false
)
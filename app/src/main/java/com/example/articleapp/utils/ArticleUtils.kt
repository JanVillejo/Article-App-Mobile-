package com.example.articleapp.utils

import android.text.format.DateUtils
import com.example.articleapp.data.local.models.Article

// list of articles categories
fun articlesBy(category: String, list: List<Article>): List<Article> =
    list.filter { it.category.equals(category, ignoreCase = true) }

fun searchArticles(query: String, list: List<Article>): List<Article> {
    val q = query.trim()
    if (q.isEmpty()) return list
    return list.filter {
        it.title.contains(q, ignoreCase = true) || it.author.contains(q, ignoreCase = true)
    }
}

fun preview(body: String): String =
    if (body.length <= 80) body else body.take(80) + "…"

// error msg
fun validateTitle(title: String?): String? = when {
    title.isNullOrBlank() -> "Title must not be empty."
    title.length > 80 -> "Title must not exceed 80 characters."
    else -> null
}

// time created
fun timeAgo(createdAt: Long): String =
    DateUtils.getRelativeTimeSpanString(
        createdAt,
        System.currentTimeMillis(),
        DateUtils.MINUTE_IN_MILLIS
    ).toString()
package com.example.articleapp.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.articleapp.data.local.models.Article
import androidx.room.TypeConverters
import com.example.articleapp.data.local.ArticleDao
import com.example.articleapp.data.local.Converters

@Database(
    entities = [Article::class],
    version = 2,
    exportSchema = false
)

@TypeConverters(Converters::class)
abstract class ArticleDatabase : RoomDatabase() {
    abstract fun articleDao(): ArticleDao
    companion object {
        @Volatile
        private var INSTANCE: ArticleDatabase? = null

        fun getInstance(context: Context): ArticleDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ArticleDatabase::class.java,
                    "article_database"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
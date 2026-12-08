package com.example.articleapp.data.repositories

import android.content.Context
import android.content.SharedPreferences
import com.example.articleapp.R
import com.example.articleapp.data.local.ArticleDao
import com.example.articleapp.data.local.models.Article
import com.example.articleapp.db.ArticleDatabase
import kotlinx.coroutines.flow.first

object ArticleRepository {

    val categories = listOf(
        "Tech",
        "News",
        "Lifestyle",
        "Science",
        "Design",
        "Food"
    )

    private const val LOREM =
        "Lorem ipsum dolor sit amet, consectetur adipiscing elit, sed do eiusmod tempor " +
                "incididunt ut labore et dolore magna aliqua. Ut enim ad minim veniam, quis nostrud " +
                "exercitation ullamco laboris nisi ut aliquip ex ea commodo consequat.\n\n" +
                "Duis aute irure dolor in reprehenderit in voluptate velit esse cillum dolore eu " +
                "fugiat nulla pariatur. Excepteur sint occaecat cupidatat non proident, sunt in " +
                "culpa qui officia deserunt mollit anim id est laborum."

    private fun hoursAgo(hours: Long): Long =
        System.currentTimeMillis() - hours * 60 * 60 * 1000

    private val sampleArticles: List<Article>
        get() = listOf(
            Article(
                category = "Tech",
                title = "What Is The Open Web",
                author = "Prototypr",
                body = LOREM,
                createdAt = hoursAgo(1),
                imageResId = R.drawable.img_article_sample_1,
                isFeatured = true
            ),
            Article(
                category = "Tech",
                title = "Why Declarative UI Is Taking Over",
                author = "Ben Cruz",
                body = LOREM,
                createdAt = hoursAgo(3),
                imageResId = R.drawable.img_article_sample_1,
                isFeatured = true
            ),
            Article(
                category = "News",
                title = "City Opens New Bus Terminal",
                author = "Carla Santos",
                body = LOREM,
                createdAt = hoursAgo(5),
                imageResId = R.drawable.img_article_temp
            ),
            Article(
                category = "News",
                title = "Schools Launch a Week of Coding Workshops",
                author = "Dino Lim",
                body = LOREM,
                createdAt = hoursAgo(8),
                imageResId = R.drawable.img_article_temp
            ),
            Article(
                category = "Science",
                title = "How Tides Shape the Coastline",
                author = "Gina Flores",
                body = LOREM,
                createdAt = hoursAgo(12),
                imageResId = R.drawable.img_article_temp
            ),
            Article(
                category = "Science",
                title = "What Sleep Does to the Brain",
                author = "Hugo Tan",
                body = LOREM,
                createdAt = hoursAgo(20),
                imageResId = R.drawable.img_article_temp
            ),
            Article(
                category = "Lifestyle",
                title = "Five Morning Habits That Stick",
                author = "Ella Ramos",
                body = LOREM,
                createdAt = hoursAgo(26),
                imageResId = R.drawable.img_article_temp
            ),
            Article(
                category = "Lifestyle",
                title = "A Beginner's Guide to Home Cooking",
                author = "Faye Ramos",
                body = LOREM,
                createdAt = hoursAgo(40),
                imageResId = R.drawable.img_article_temp
            ),
            Article(
                category = "Design",
                title = "Why White Space Matters",
                author = "Ivan Lopez",
                body = LOREM,
                createdAt = hoursAgo(50),
                imageResId = R.drawable.img_article_temp
            ),
            Article(
                category = "Design",
                title = "Choosing Fonts That Fit Your Story",
                author = "Jade Uy",
                body = LOREM,
                createdAt = hoursAgo(60),
                imageResId = R.drawable.img_article_temp
            ),
            Article(
                category = "Food",
                title = "Easy Weeknight Pasta",
                author = "Lia Gomez",
                body = LOREM,
                createdAt = hoursAgo(70),
                imageResId = R.drawable.img_reco_sample
            ),
            Article(
                category = "Food",
                title = "A Quick Guide to Filipino Breakfasts",
                author = "Marco Dela Cruz",
                body = LOREM,
                createdAt = hoursAgo(80),
                imageResId = R.drawable.img_reco_sample
            )
        )

    private const val PREFS_NAME = "article_prefs"
    private const val KEY_FAVORITES = "favorite_ids"
    private const val KEY_NAME = "profile_name"

    private lateinit var articleDao: ArticleDao
    private var prefs: SharedPreferences? = null

    private val favoriteIds = mutableSetOf<Long>()

    fun initialize(context: Context) {
        articleDao = ArticleDatabase
            .getInstance(context.applicationContext)
            .articleDao()

        prefs = context.applicationContext.getSharedPreferences(
            PREFS_NAME,
            Context.MODE_PRIVATE
        )

        favoriteIds.clear()
        favoriteIds.addAll(
            prefs?.getStringSet(KEY_FAVORITES, emptySet())
                .orEmpty()
                .mapNotNull { it.toLongOrNull() }
        )
    }

    suspend fun seedSampleArticlesIfNeeded() {
        if (articleDao.getArticleCount() == 0) {
            articleDao.insertArticles(sampleArticles)
        }
    }

    fun getAllArticles() = articleDao.getAllArticles()

    fun getMyArticles() = articleDao.getMyArticles()

    suspend fun getById(id: Long): Article? =
        articleDao.getArticleById(id)

    suspend fun getMyArticle(id: Long): Article? =
        articleDao.getArticleById(id)
            ?.takeIf { it.isUserCreated }

    suspend fun addArticle(
        category: String,
        title: String,
        body: String,
        imageUris: List<String> = emptyList()
    ): Long {
        val article = Article(
            id = 0,
            category = category,
            title = title.trim(),
            author = getProfileName(),
            body = body.trim(),
            createdAt = System.currentTimeMillis(),
            isUserCreated = true,
            imageUris = imageUris
        )

        return articleDao.insertArticle(article)
    }

    suspend fun updateArticle(
        id: Long,
        category: String,
        title: String,
        body: String,
        imageUris: List<String>
    ) {
        val existingArticle = getMyArticle(id) ?: return

        val updatedArticle = existingArticle.copy(
            category = category,
            title = title.trim(),
            body = body.trim(),
            imageUris = imageUris
        )

        articleDao.updateArticle(updatedArticle)
    }

    suspend fun deleteArticle(id: Long) {
        articleDao.deleteArticle(id)

        if (favoriteIds.remove(id)) {
            saveFavorites()
        }
    }

    fun isFavorite(id: Long): Boolean =
        id in favoriteIds

    fun toggleFavorite(id: Long) {
        if (!favoriteIds.add(id)) {
            favoriteIds.remove(id)
        }

        saveFavorites()
    }

    suspend fun getFavorites(): List<Article> {
        val allArticles = articleDao.getAllArticles().first()
        return allArticles.filter { it.id in favoriteIds }
    }

    private fun saveFavorites() {
        prefs?.edit()
            ?.putStringSet(
                KEY_FAVORITES,
                favoriteIds.map { it.toString() }.toSet()
            )
            ?.apply()
    }

    fun getProfileName(): String =
        prefs?.getString(KEY_NAME, null)
            ?.takeIf { it.isNotBlank() }
            ?: "Reader"

    fun setProfileName(name: String) {
        prefs?.edit()
            ?.putString(KEY_NAME, name)
            ?.apply()
    }
}
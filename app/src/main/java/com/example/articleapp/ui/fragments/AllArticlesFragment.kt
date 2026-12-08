package com.example.articleapp.ui.fragments

import android.os.Bundle
import androidx.fragment.app.Fragment
import com.example.articleapp.data.local.models.Article
import com.example.articleapp.data.repositories.ArticleRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class AllArticlesFragment : Fragment() {

    companion object {
        private const val ARG_CATEGORY = "category"

        fun newInstance(category: String? = null) =
            AllArticlesFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_CATEGORY, category)
                }
            }
    }

    private val category: String?
        get() = arguments?.getString(ARG_CATEGORY)

    val articlesToShow: Flow<List<Article>>
        get() = ArticleRepository.getAllArticles().map { articles ->
            if (category == null) {
                articles
            } else {
                articles.filter {
                    it.category.equals(category, ignoreCase = true)
                }
            }
        }
}
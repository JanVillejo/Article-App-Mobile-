package com.example.articleapp.ui.fragments

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.articleapp.R
import com.example.articleapp.data.local.models.Article
import com.example.articleapp.data.repositories.ArticleRepository
import com.example.articleapp.databinding.LibraryViewAllBinding
import com.example.articleapp.ui.adapters.LibraryArticleAdapter
import com.example.articleapp.ui.main.MainActivity
import kotlinx.coroutines.launch

class ArticlesViewAllFragment : Fragment(R.layout.library_view_all) {

    private var _binding: LibraryViewAllBinding? = null
    private val binding get() = _binding!!

    private enum class ArticleFilter {
        ALL,
        FEATURED,
        RECENT
    }

    private var selectedFilter = ArticleFilter.ALL
    private var allArticles = emptyList<Article>()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        _binding = LibraryViewAllBinding.bind(view)

        val activity = requireActivity() as MainActivity

        val adapter = LibraryArticleAdapter { article ->
            activity.openArticle(article.id)
        }

        binding.libraryRecyclerView.adapter = adapter

        binding.categoryChipGroup.setOnCheckedStateChangeListener { group, _ ->
            selectedFilter = when (group.checkedChipId) {
                R.id.categoryFeaturedChip -> ArticleFilter.FEATURED
                R.id.categoryRecentChip -> ArticleFilter.RECENT
                else -> ArticleFilter.ALL
            }

            updateList(adapter)
        }

        updateList(adapter)

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                ArticleRepository.getAllArticles().collect { articles ->
                    allArticles = articles
                    updateList(adapter)
                }
            }
        }
    }

    private fun updateList(adapter: LibraryArticleAdapter) {
        val articlesToShow = when (selectedFilter) {
            ArticleFilter.ALL -> {
                allArticles.sortedByDescending { it.createdAt }
            }

            ArticleFilter.FEATURED -> {
                allArticles
                    .filter { it.isFeatured }
                    .sortedByDescending { it.createdAt }
            }

            ArticleFilter.RECENT -> {
                allArticles.sortedByDescending { it.createdAt }
            }
        }

        adapter.submitList(articlesToShow)
    }

    override fun onStart() {
        super.onStart()

        val activity = requireActivity() as MainActivity
        activity.setToolbarVisible(true)
        activity.showBackArrow(true)
    }

    override fun onStop() {
        super.onStop()

        val activity = requireActivity() as MainActivity
        activity.showBackArrow(false)
        activity.setToolbarVisible(false)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
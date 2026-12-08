package com.example.articleapp.ui.fragments

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.articleapp.ui.main.MainActivity
import com.example.articleapp.R
import com.example.articleapp.ui.adapters.NewsListAdapter
import com.example.articleapp.databinding.NewsViewAllBinding
import com.example.articleapp.data.repositories.ArticleRepository
import com.example.articleapp.utils.articlesBy
import kotlinx.coroutines.launch

class NewsViewAllFragment :
    Fragment(R.layout.news_view_all) {

    private var _binding: NewsViewAllBinding? = null
    private val binding get() = _binding!!

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = NewsViewAllBinding.bind(view)

        val adapter = NewsListAdapter { article ->
            (requireActivity() as MainActivity).openArticle(article.id)
        }

        binding.newsRecyclerView.adapter = adapter

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                ArticleRepository.getAllArticles().collect { allArticles ->
                    val newsArticles = articlesBy(NEWS_CATEGORY, allArticles)
                    adapter.submitList(newsArticles)
                }
            }
        }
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

    companion object {
        private const val NEWS_CATEGORY = "News"
    }
}
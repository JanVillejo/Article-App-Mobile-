package com.example.articleapp.ui.fragments

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.articleapp.ui.main.MainActivity
import com.example.articleapp.R
import com.example.articleapp.ui.adapters.LibraryArticleAdapter
import com.example.articleapp.databinding.LibraryViewAllBinding
import com.example.articleapp.data.local.models.Article
import com.example.articleapp.data.repositories.ArticleRepository
import com.example.articleapp.utils.articlesBy
import com.example.articleapp.utils.categoryOfChip
import com.example.articleapp.utils.styleCategoryChips
import kotlinx.coroutines.launch

class ArticlesViewAllFragment : Fragment(R.layout.library_view_all) {

    private var _binding: LibraryViewAllBinding? = null
    private val binding get() = _binding!!

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = LibraryViewAllBinding.bind(view)

        val activity = requireActivity() as MainActivity

        val adapter = LibraryArticleAdapter { article ->
            activity.openArticle(article.id)
        }

        binding.libraryRecyclerView.adapter = adapter

        var allArticles = emptyList<Article>()
        var selectedCategory: String? =
            categoryOfChip(binding.categoryChipGroup.checkedChipId)

        styleCategoryChips(
            binding.categoryChipGroup,
            binding.categoryChipGroup.checkedChipId
        )
        fun updateList() {
            val articlesToShow = if (selectedCategory == null) {
                allArticles
            } else {
                articlesBy(selectedCategory!!, allArticles)
            }

            adapter.submitList(articlesToShow)
        }
        binding.categoryChipGroup.setOnCheckedStateChangeListener { group, _ ->
            styleCategoryChips(group, group.checkedChipId)

            selectedCategory = categoryOfChip(group.checkedChipId)
            updateList()
        }
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                ArticleRepository.getAllArticles().collect { articles ->
                    allArticles = articles
                    updateList()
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
}
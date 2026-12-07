package com.example.articleapp.ui.fragments

import android.content.Context
import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import androidx.core.widget.doOnTextChanged
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.articleapp.ui.main.MainActivity
import com.example.articleapp.R
import com.example.articleapp.data.local.models.Article
import com.example.articleapp.ui.adapters.LibraryArticleAdapter
import com.example.articleapp.databinding.FragmentSearchBinding
import com.example.articleapp.data.repositories.ArticleRepository
import com.example.articleapp.utils.articlesBy
import com.example.articleapp.utils.categoryOfChip
import com.example.articleapp.utils.searchArticles
import com.example.articleapp.utils.styleCategoryChips
import kotlinx.coroutines.launch

class SearchFragment : Fragment(R.layout.fragment_search) {

    private var _binding: FragmentSearchBinding? = null
    private val binding get() = _binding!!

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentSearchBinding.bind(view)

        val adapter = LibraryArticleAdapter { article ->
            (requireActivity() as MainActivity).openArticle(article.id)
        }

        binding.libraryRecyclerView.adapter = adapter

        var query = ""
        var category: String? = null
        var allArticles = emptyList<Article>()

        fun refresh() {
            val selectedCategory = category

            val articlesInCategory = if (selectedCategory == null) {
                allArticles
            } else {
                articlesBy(selectedCategory, allArticles)
            }

            val results = searchArticles(query, articlesInCategory)

            adapter.submitList(results)
            binding.emptyText.visibility =
                if (results.isEmpty()) View.VISIBLE else View.GONE
        }

        styleCategoryChips(
            binding.categoryChipGroup,
            binding.categoryChipGroup.checkedChipId
        )

        binding.searchInput.doOnTextChanged { text, _, _, _ ->
            query = text?.toString().orEmpty()
            refresh()
        }

        binding.categoryChipGroup.setOnCheckedStateChangeListener { group, _ ->
            styleCategoryChips(group, group.checkedChipId)
            category = categoryOfChip(group.checkedChipId)
            refresh()
        }

        binding.searchInput.setOnEditorActionListener { inputView, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                val inputMethodManager = requireContext()
                    .getSystemService(Context.INPUT_METHOD_SERVICE)
                        as InputMethodManager

                inputMethodManager.hideSoftInputFromWindow(
                    inputView.windowToken,
                    0
                )

                true
            } else {
                false
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                ArticleRepository.getAllArticles().collect { articles ->
                    allArticles = articles
                    refresh()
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
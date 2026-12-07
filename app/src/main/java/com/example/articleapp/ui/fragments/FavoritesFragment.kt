package com.example.articleapp.ui.fragments

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.articleapp.ui.main.MainActivity
import com.example.articleapp.R
import com.example.articleapp.ui.adapters.LibraryArticleAdapter
import com.example.articleapp.databinding.FragmentFavoritesBinding
import com.example.articleapp.data.repositories.ArticleRepository
import kotlinx.coroutines.launch

class FavoritesFragment : Fragment(R.layout.fragment_favorites) {
    private var _binding: FragmentFavoritesBinding? = null
    private val binding get() = _binding!!

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentFavoritesBinding.bind(view)

        val adapter = LibraryArticleAdapter { article ->
            (requireActivity() as MainActivity).openArticle(article.id)
        }

        binding.favoritesRecyclerView.adapter = adapter

        viewLifecycleOwner.lifecycleScope.launch {
            val favorites = ArticleRepository.getFavorites()

            if (_binding == null) return@launch

            adapter.submitList(favorites)
            binding.favoritesEmptyTextView.visibility =
                if (favorites.isEmpty()) View.VISIBLE else View.GONE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
package com.example.articleapp.ui.fragments

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import com.example.articleapp.R
import com.example.articleapp.databinding.FragmentFeaturedBinding

class FeaturedFragment : Fragment(R.layout.fragment_featured) {
    private var _binding: FragmentFeaturedBinding? = null
    private val binding get() = _binding!!

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentFeaturedBinding.bind(view)

        // Connect api featured-articles endpoint hereee
        binding.featuredRecyclerView.visibility = View.GONE
        binding.featuredEmptyTextView.visibility = View.VISIBLE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

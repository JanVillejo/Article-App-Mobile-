package com.example.articleapp.ui.fragments

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import com.example.articleapp.R
import com.example.articleapp.databinding.FragmentDeletedArticlesBinding
import com.example.articleapp.ui.main.MainActivity

class DeletedArticlesFragment : Fragment(R.layout.fragment_deleted_articles) {

    private var _binding: FragmentDeletedArticlesBinding? = null
    private val binding get() = _binding!!

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        _binding = FragmentDeletedArticlesBinding.bind(view)

        binding.deletedArticlesEmptyTextView.text =
            "Deleted articles will appear here."

        binding.deletedArticlesEmptyTextView.visibility = View.VISIBLE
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
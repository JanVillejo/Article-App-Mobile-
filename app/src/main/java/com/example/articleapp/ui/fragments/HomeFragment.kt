package com.example.articleapp.ui.fragments

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.PopupMenu
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.PagerSnapHelper
import androidx.recyclerview.widget.RecyclerView
import com.example.articleapp.ui.main.MainActivity
import com.example.articleapp.R
import com.example.articleapp.ui.adapters.BreakingNewsAdapter
import com.example.articleapp.ui.adapters.LibraryArticleAdapter
import com.example.articleapp.databinding.FragmentHomeBinding
import com.example.articleapp.data.repositories.ArticleRepository
import com.example.articleapp.utils.articlesBy
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

class HomeFragment : Fragment(R.layout.fragment_home) {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private var snapHelper: PagerSnapHelper? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentHomeBinding.bind(view)

        val activity = requireActivity() as MainActivity

        binding.searchImageButton.setOnClickListener { activity.openSearch() }
        binding.newsViewAllTextView.setOnClickListener { activity.openNewsViewAll() }
        binding.libraryViewAllTextView.setOnClickListener { activity.openAllArticles() }
        binding.menuImageButton.setOnClickListener { showMenu(activity) }
        binding.notificationsImageButton.setOnClickListener { showNotifications() }

        val newsAdapter = BreakingNewsAdapter { article ->
            activity.openArticle(article.id)
        }

        binding.breakingRecyclerView.adapter = newsAdapter

        val libraryAdapter = LibraryArticleAdapter { article ->
            activity.openArticle(article.id)
        }

        binding.libraryRecyclerView.adapter = libraryAdapter
        val helper = PagerSnapHelper()
        snapHelper = helper
        helper.attachToRecyclerView(binding.breakingRecyclerView)

        binding.breakingRecyclerView.addOnScrollListener(
            object : RecyclerView.OnScrollListener() {
                override fun onScrollStateChanged(
                    recyclerView: RecyclerView,
                    newState: Int
                ) {
                    if (newState != RecyclerView.SCROLL_STATE_IDLE) return

                    val layoutManager = recyclerView.layoutManager ?: return
                    val snapView = helper.findSnapView(layoutManager) ?: return
                    val position = layoutManager.getPosition(snapView)

                    updateDots(position)
                }
            }
        )
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                ArticleRepository.getAllArticles().collect { allArticles ->
                    val news = articlesBy(NEWS_CATEGORY, allArticles)
                    newsAdapter.submitList(news)
                    setupDots(news.size)
                    libraryAdapter.submitList(allArticles)
                }
            }
        }
    }

    private fun showMenu(activity: MainActivity) {
        val popup = PopupMenu(requireContext(), binding.menuImageButton)

        popup.menu.add(0, MENU_WRITE, 1, "Write an article")
        popup.menu.add(0, MENU_SIGNOUT, 2, "Sign out")

        popup.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                MENU_WRITE -> activity.openEditor(null)

                MENU_SIGNOUT -> {
                    val dialog = MaterialAlertDialogBuilder(requireContext())
                        .setTitle("Sign out?")
                        .setMessage("Are you sure you want to sign out?")
                        .setNegativeButton("Cancel", null)
                        .setPositiveButton("Sign out") { _, _ ->
                            activity.signOut()
                        }
                        .create()

                    dialog.show()

                    dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                        .setTextColor(Color.BLACK)

                    dialog.getButton(AlertDialog.BUTTON_NEGATIVE)
                        .setTextColor(Color.BLACK)
                }
            }

            true
        }

        popup.show()
    }

    private fun showNotifications() {
        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setTitle("Notifications")
            .setMessage(
                "You're all caught up. New articles and updates will show up here."
            )
            .setPositiveButton("OK", null)
            .create()

        dialog.show()

        dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            .setTextColor(Color.BLACK)
    }

    private fun setupDots(count: Int) {
        binding.dotsContainer.removeAllViews()

        repeat(count) {
            val dot = View(requireContext())

            val params = LinearLayout.LayoutParams(dp(6), dp(6)).apply {
                marginStart = dp(3)
                marginEnd = dp(3)
            }

            binding.dotsContainer.addView(dot, params)
        }

        updateDots(0)
    }

    private fun updateDots(selected: Int) {
        val container = binding.dotsContainer

        for (i in 0 until container.childCount) {
            val dot = container.getChildAt(i)
            val active = i == selected

            dot.setBackgroundResource(
                if (active) {
                    R.drawable.ic_dot_active
                } else {
                    R.drawable.ic_dot_inactive
                }
            )

            dot.layoutParams =
                (dot.layoutParams as LinearLayout.LayoutParams).apply {
                    width = if (active) dp(20) else dp(6)
                }
        }
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }

    override fun onDestroyView() {
        snapHelper?.attachToRecyclerView(null)
        snapHelper = null

        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val NEWS_CATEGORY = "News"
        private const val MENU_WRITE = 1
        private const val MENU_SIGNOUT = 2
    }
}
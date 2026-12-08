package com.example.articleapp.ui.fragments

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.View
import android.app.Dialog
import android.graphics.drawable.ColorDrawable
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.viewpager2.widget.ViewPager2
import com.example.articleapp.R
import com.example.articleapp.databinding.FragmentArticleViewBinding
import com.example.articleapp.data.repositories.ArticleRepository
import com.example.articleapp.ui.adapters.ArticleImagePagerAdapter
import com.example.articleapp.utils.timeAgo
import kotlinx.coroutines.launch

class ArticleViewFragment : Fragment(R.layout.fragment_article_view) {

    private var _binding: FragmentArticleViewBinding? = null
    private val binding get() = _binding!!

    private var pageChangeCallback: ViewPager2.OnPageChangeCallback? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentArticleViewBinding.bind(view)

        binding.backImageButton.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        viewLifecycleOwner.lifecycleScope.launch {
            val articleId = requireArguments().getLong(ARG_ID)
            val article = ArticleRepository.getById(articleId)

            if (_binding == null) return@launch

            if (article == null) {
                parentFragmentManager.popBackStack()
                return@launch
            }

            binding.articleCategoryTextView.text = article.category
            binding.articleTitleTextView.text = article.title
            binding.articleTimeTextView.text = timeAgo(article.createdAt)
            binding.articleAuthorTextView.text = article.author
            binding.articleBodyTextView.text = article.body

            val imageUris = article.imageUris

            binding.articleImagesViewPager.adapter =
                ArticleImagePagerAdapter(
                    imageUris = imageUris,
                    fallBackImageResID = article.imageResId,
                    onImageClick = { imageUri ->
                        showFullScreenImage(imageUri, article.imageResId)
                    }
                )

            setupImageDots(imageUris.size)

            fun updateBookmark() {
                val icon = if (ArticleRepository.isFavorite(article.id)) {
                    R.drawable.ic_favorites
                } else {
                    R.drawable.ic_favorites_border
                }

                binding.bookmarkImageButton.setImageResource(icon)
            }

            updateBookmark()

            binding.bookmarkImageButton.setOnClickListener {
                ArticleRepository.toggleFavorite(article.id)
                updateBookmark()
            }
        }
    }

    private fun setupImageDots(imageCount: Int) {
        binding.articleImageDots.removeAllViews()

        if (imageCount <= 1) {
            binding.articleImageDots.visibility = View.GONE
            return
        }

        binding.articleImageDots.visibility = View.VISIBLE

        val dots = mutableListOf<View>()
        val density = resources.displayMetrics.density
        val dotSize = (8 * density).toInt()
        val dotMargin = (4 * density).toInt()

        repeat(imageCount) {
            val dot = View(requireContext()).apply {
                layoutParams = LinearLayout.LayoutParams(
                    dotSize,
                    dotSize
                ).apply {
                    marginStart = dotMargin
                    marginEnd = dotMargin
                }

                background = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    setColor(Color.LTGRAY)
                }
            }

            binding.articleImageDots.addView(dot)
            dots.add(dot)
        }

        fun updateDots(selectedPosition: Int) {
            dots.forEachIndexed { index, dot ->
                (dot.background as GradientDrawable).setColor(
                    if (index == selectedPosition) Color.BLACK else Color.LTGRAY
                )
            }
        }

        updateDots(0)

        pageChangeCallback?.let {
            binding.articleImagesViewPager.unregisterOnPageChangeCallback(it)
        }

        pageChangeCallback = object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                updateDots(position)
            }
        }

        binding.articleImagesViewPager.registerOnPageChangeCallback(
            pageChangeCallback!!
        )
    }



    override fun onDestroyView() {
        pageChangeCallback?.let { callback ->
            _binding?.articleImagesViewPager
                ?.unregisterOnPageChangeCallback(callback)
        }

        pageChangeCallback = null
        _binding = null
        super.onDestroyView()
    }

    private fun showFullScreenImage(
        imageUri: String?,
        fallbackImageResId: Int
    ) {
        val dialog = Dialog(
            requireContext(),
            android.R.style.Theme_Black_NoTitleBar_Fullscreen
        )
        val imageView = ImageView(requireContext()).apply {

            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )

            scaleType = ImageView.ScaleType.FIT_CENTER
            setBackgroundColor(Color.BLACK)

            if (imageUri.isNullOrBlank()) {
                setImageResource(fallbackImageResId)
            } else {
                setImageURI(android.net.Uri.parse(imageUri))
            }

            setOnClickListener {
                dialog.dismiss()
            }
        }

        dialog.setContentView(imageView)

        dialog.window?.setBackgroundDrawable(
            ColorDrawable(Color.BLACK)
        )

        dialog.show()

        dialog.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )
    }


    companion object {
        private const val ARG_ID = "article_id"

        fun newInstance(articleId: Long): ArticleViewFragment {
            return ArticleViewFragment().apply {
                arguments = Bundle().apply {
                    putLong(ARG_ID, articleId)
                }
            }
        }
    }
}
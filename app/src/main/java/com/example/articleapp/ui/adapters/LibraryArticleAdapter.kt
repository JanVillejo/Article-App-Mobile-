package com.example.articleapp.ui.adapters

import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.example.articleapp.R
import com.example.articleapp.data.local.models.Article
import com.example.articleapp.data.repositories.ArticleRepository
import com.example.articleapp.databinding.ItemLibraryArticleCardBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class LibraryArticleAdapter(
    private val onClick: (Article) -> Unit
) : ListAdapter<Article, LibraryArticleAdapter.ViewHolder>(LibraryDiff) {

    class ViewHolder(
        val binding: ItemLibraryArticleCardBinding
    ) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {
        val binding = ItemLibraryArticleCardBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )

        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val article = getItem(position)
        val binding = holder.binding

        val imageUri = article.imageUris.firstOrNull {
            it.isNotBlank()
        }

        if (imageUri != null) {
            binding.libraryImageView.setImageURI(Uri.parse(imageUri))
        } else {
            binding.libraryImageView.setImageResource(article.imageResId)
        }

        binding.libraryCategoryTextView.text =
            if (article.isFeatured) {
                "Featured Article"
            } else {
                "Article"
            }

        binding.libraryTitleTextView.text = article.title

        binding.libraryAuthorTextView.text =
            if (article.isUserCreated) {
                ArticleRepository.getProfileName()
            } else {
                article.author
            }

        if (article.isUserCreated) {
            val preferences = holder.itemView.context.getSharedPreferences(
                "profile_preferences",
                0
            )

            val uri = preferences.getString("profile_image_uri", null)
            val remoteAvatar = preferences.getString("profile_image_remote", null)

            when {
                !uri.isNullOrBlank() -> {
                    binding.libraryAuthorImageView.load(Uri.parse(uri)) {
                        placeholder(R.drawable.img_my_profile)
                        error(R.drawable.img_my_profile)
                    }
                }

                !remoteAvatar.isNullOrBlank() -> {
                    binding.libraryAuthorImageView.load(remoteAvatar) {
                        placeholder(R.drawable.img_my_profile)
                        error(R.drawable.img_my_profile)
                    }
                }

                else -> {
                    binding.libraryAuthorImageView.setImageResource(
                        R.drawable.img_my_profile
                    )
                }
            }
        } else {
            binding.libraryAuthorImageView.setImageResource(
                R.drawable.img_sample_profile
            )
        }

        binding.libraryTimeTextView.text =
            " • ${formatDate(article.createdAt)}"

        holder.itemView.setOnClickListener {
            onClick(article)
        }
    }
}

private fun formatDate(millis: Long): String {
    return SimpleDateFormat(
        "MMM d, yyyy",
        Locale.getDefault()
    ).format(Date(millis))
}

private object LibraryDiff : DiffUtil.ItemCallback<Article>() {

    override fun areItemsTheSame(
        oldItem: Article,
        newItem: Article
    ): Boolean {
        return oldItem.id == newItem.id
    }

    override fun areContentsTheSame(
        oldItem: Article,
        newItem: Article
    ): Boolean {
        return oldItem == newItem
    }
}
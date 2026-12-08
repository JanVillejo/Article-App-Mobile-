
package com.example.articleapp.ui.adapters

import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.articleapp.data.repositories.ArticleRepository
import com.example.articleapp.data.local.models.Article
import com.example.articleapp.databinding.ItemFeaturedArticleCardHomeBinding
import com.example.articleapp.utils.setOnSingleClickListener
import com.example.articleapp.utils.timeAgo

class FeaturedArticlesAdapter(
    private val onClick: (Article) -> Unit
) : ListAdapter<Article, FeaturedArticlesAdapter.ViewHolder>(FeaturedDiff) {

    class ViewHolder(
        val binding: ItemFeaturedArticleCardHomeBinding
    ) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemFeaturedArticleCardHomeBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val article = getItem(position)
        val binding = holder.binding

        val imageUri = article.imageUris.firstOrNull { it.isNotBlank() }

        if (imageUri != null) {
            binding.newsImageView.setImageURI(Uri.parse(imageUri))
        } else {
            binding.newsImageView.setImageResource(article.imageResId)
        }

        binding.articleTypeTextView.text = "Featured Article"
        binding.authorNameTextView.text =
            if (article.isUserCreated) ArticleRepository.getProfileName()
            else article.author

        binding.timeTextView.text = "• ${timeAgo(article.createdAt)}"
        binding.titleTextView.text = article.title
        binding.readArticleTextView.setOnSingleClickListener {
            onClick(article)
        }

        holder.itemView.setOnClickListener {
            onClick(article)
        }
    }

    private object FeaturedDiff : DiffUtil.ItemCallback<Article>() {
        override fun areItemsTheSame(
            oldItem: Article,
            newItem: Article
        ) = oldItem.id == newItem.id

        override fun areContentsTheSame(
            oldItem: Article,
            newItem: Article
        ) = oldItem == newItem
    }
}

package com.example.articleapp.ui.adapters

import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.articleapp.data.local.models.Article
import com.example.articleapp.databinding.ItemNewsArticleCardHomeBinding
import com.example.articleapp.utils.timeAgo

class BreakingNewsAdapter(
    private val onClick: (Article) -> Unit
) : ListAdapter<Article, BreakingNewsAdapter.ViewHolder>(BreakingDiff) {

    class ViewHolder(
        val binding: ItemNewsArticleCardHomeBinding
    ) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemNewsArticleCardHomeBinding.inflate(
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

        binding.categoryTextView.text = article.category
        binding.authorNameTextView.text = article.author
        binding.timeTextView.text = "• ${timeAgo(article.createdAt)}"
        binding.titleTextView.text = article.title

        holder.itemView.setOnClickListener {
            onClick(article)
        }
    }

    private object BreakingDiff : DiffUtil.ItemCallback<Article>() {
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

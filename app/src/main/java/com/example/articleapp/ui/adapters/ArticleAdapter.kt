package com.example.articleapp.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.articleapp.databinding.ItemLibraryArticleCardBinding
import com.example.articleapp.data.local.models.Article
import com.example.articleapp.utils.timeAgo

class ArticleAdapter(
    private val onClick: (Article) -> Unit
) : ListAdapter<Article, ArticleAdapter.ViewHolder>(ArticleDiff) {

    class ViewHolder(val binding: ItemLibraryArticleCardBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemLibraryArticleCardBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val article = getItem(position)
        holder.binding.libraryTitleTextView.text = article.title
        holder.binding.libraryAuthorTextView.text = "${article.author} • ${timeAgo(article.createdAt)}"
        holder.itemView.setOnClickListener { onClick(article) }
    }
}
private object ArticleDiff : DiffUtil.ItemCallback<Article>() {
    override fun areItemsTheSame(oldItem: Article, newItem: Article) = oldItem.id == newItem.id
    override fun areContentsTheSame(oldItem: Article, newItem: Article) = oldItem == newItem
}

//fun articlesToShow() {}


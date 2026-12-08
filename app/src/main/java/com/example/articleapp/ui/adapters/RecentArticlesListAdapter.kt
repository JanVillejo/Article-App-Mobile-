package com.example.articleapp.ui.adapters

import com.example.articleapp.data.repositories.ArticleRepository
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.articleapp.databinding.ItemNewsArticleCardListBinding
import com.example.articleapp.data.local.models.Article
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class NewsListAdapter(
    private val onClick: (Article) -> Unit
) : ListAdapter<Article, NewsListAdapter.ViewHolder>(NewsListDiff) {

    class ViewHolder(val binding: ItemNewsArticleCardListBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemNewsArticleCardListBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val article = getItem(position)
        holder.binding.newsCategoryTextView.text = article.category
        holder.binding.newsTitleTextView.text = article.title
        holder.binding.newsAuthorTextView.text = if (article.isUserCreated) ArticleRepository.getProfileName() else article.author
        holder.binding.newsTimeTextView.text = " • ${formatDate(article.createdAt)}"
        holder.itemView.setOnClickListener { onClick(article) }
    }
}

private fun formatDate(millis: Long): String =
    SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(Date(millis))

private object NewsListDiff : DiffUtil.ItemCallback<Article>() {
    override fun areItemsTheSame(oldItem: Article, newItem: Article) = oldItem.id == newItem.id
    override fun areContentsTheSame(oldItem: Article, newItem: Article) = oldItem == newItem
}

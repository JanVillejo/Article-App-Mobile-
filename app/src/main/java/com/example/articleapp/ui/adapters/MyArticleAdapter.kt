package com.example.articleapp.ui.adapters

import coil.load
import com.example.articleapp.data.repositories.ArticleRepository
import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.articleapp.databinding.FragmentMyArticleBinding
import com.example.articleapp.data.local.models.Article
import com.example.articleapp.utils.timeAgo

class MyArticleAdapter(
    private val onOpen: (Article) -> Unit,
    private val onEdit: (Article) -> Unit,
    private val onDelete: (Article) -> Unit
) : ListAdapter<Article, MyArticleAdapter.ViewHolder>(MyArticleDiff) {

    class ViewHolder(
        val binding: FragmentMyArticleBinding
    ) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {
        val binding = FragmentMyArticleBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )

        return ViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: ViewHolder,
        position: Int
    ) {
        val article = getItem(position)
        val imageView = holder.binding.myArticleImageView
        val firstImageUri = article.imageUris.firstOrNull()

        if (!firstImageUri.isNullOrBlank()) {
            imageView.setImageURI(Uri.parse(firstImageUri))
        } else {
            imageView.setImageResource(article.imageResId)
        }
        holder.binding.myArticleTitleTextView.text = article.title
        holder.binding.myMetaTextView.text =
            "${ArticleRepository.getProfileName()} • ${timeAgo(article.createdAt)}"

        holder.itemView.setOnClickListener {
            onOpen(article)
        }

        holder.binding.articleEditImageButton.setOnClickListener {
            onEdit(article)
        }

        holder.binding.articleDeleteImageButton.setOnClickListener {
            onDelete(article)
        }
    }
}

private object MyArticleDiff : DiffUtil.ItemCallback<Article>() {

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
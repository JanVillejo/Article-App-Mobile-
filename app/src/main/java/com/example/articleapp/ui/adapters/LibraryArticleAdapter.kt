package com.example.articleapp.ui.adapters

import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.articleapp.data.local.models.Article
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

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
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

        val imageUri = article.imageUris.firstOrNull { it.isNotBlank() }

        if (imageUri != null) {
            binding.libraryImageView.setImageURI(Uri.parse(imageUri))
        } else {
            binding.libraryImageView.setImageResource(article.imageResId)
        }

        binding.libraryCategoryTextView.text = article.category
        binding.libraryTitleTextView.text = article.title
        binding.libraryAuthorTextView.text = article.author
        binding.libraryTimeTextView.text = " • ${formatDate(article.createdAt)}"

        holder.itemView.setOnClickListener {
            onClick(article)
        }
    }
}

private fun formatDate(millis: Long): String =
    SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(Date(millis))

private object LibraryDiff : DiffUtil.ItemCallback<Article>() {
    override fun areItemsTheSame(
        oldItem: Article,
        newItem: Article
    ) = oldItem.id == newItem.id

    override fun areContentsTheSame(
        oldItem: Article,
        newItem: Article
    ) = oldItem == newItem
}

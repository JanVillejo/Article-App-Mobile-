package com.example.articleapp.ui.adapters

import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.articleapp.databinding.UploadedArticleImageBinding

class ArticleImagePagerAdapter(
    private val imageUris: List<String>,
    private val fallBackImageResID: Int,
    private val onImageClick: (String?) -> Unit
) : RecyclerView.Adapter<ArticleImagePagerAdapter.ImageViewHolder>() {

    class ImageViewHolder(
        private val binding: UploadedArticleImageBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(
            imageUri: String?,
            fallBackImageResID: Int,
            onImageClick: (String?) -> Unit
        ) {
            if (imageUri.isNullOrBlank()) {
                binding.articleCarouselImageView
                    .setImageResource(fallBackImageResID)
            } else {
                binding.articleCarouselImageView
                    .setImageURI(Uri.parse(imageUri))
            }

            binding.articleCarouselImageView.setOnClickListener {
                onImageClick(imageUri)
            }
        }
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ImageViewHolder {
        val binding = UploadedArticleImageBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )

        return ImageViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: ImageViewHolder,
        position: Int
    ) {
        val imageUri = imageUris.getOrNull(position)

        holder.bind(
            imageUri,
            fallBackImageResID,
            onImageClick
        )
    }

    override fun getItemCount(): Int =
        imageUris.size.coerceAtLeast(1)
}

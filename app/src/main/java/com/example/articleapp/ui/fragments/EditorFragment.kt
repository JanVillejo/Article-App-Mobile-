package com.example.articleapp.ui.fragments

import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.articleapp.ui.main.MainActivity
import com.example.articleapp.R
import com.example.articleapp.databinding.FragmentEditorBinding
import com.example.articleapp.data.repositories.ArticleRepository
import com.example.articleapp.utils.setOnSingleClickListener
import com.example.articleapp.utils.validateTitle
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

class EditorFragment : Fragment(R.layout.fragment_editor) {

    private var _binding: FragmentEditorBinding? = null
    private val binding get() = _binding!!
    private var selectedImageUris: List<String> = emptyList()

    private val pickImages =
        registerForActivityResult(ActivityResultContracts.GetMultipleContents()) { uris ->
            if (_binding == null) return@registerForActivityResult
            val savedPaths = uris.mapNotNull { uri ->
                copyImageToAppStorage(uri)
            }

            if (savedPaths.isNotEmpty()) {
                selectedImageUris = savedPaths
            }

            binding.imagesTextInputEditText.setText(
                when (selectedImageUris.size) {
                    0 -> getString(R.string.upload_article_images)
                    1 -> getString(R.string.one_image_selected)
                    else -> getString(
                        R.string.multiple_images_selected,
                        selectedImageUris.size
                    )
                }
            )
        }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentEditorBinding.bind(view)

        val editingId = requireArguments()
            .getLong(ARG_ID, NO_ID)
            .takeIf { it != NO_ID }

        binding.categoryInputAutoCompleteTextView.setAdapter(
            ArrayAdapter(
                requireContext(),
                android.R.layout.simple_list_item_1,
                ArticleRepository.categories
            )
        )

        binding.imagesTextInputEditText.setOnSingleClickListener {
            pickImages.launch("image/*")
        }

        viewLifecycleOwner.lifecycleScope.launch {
            val existing = editingId?.let {
                ArticleRepository.getMyArticle(it)
            }

            if (_binding == null) return@launch

            binding.categoryInputAutoCompleteTextView.setText(
                existing?.category ?: ArticleRepository.categories.first(),
                false
            )

            if (existing == null) {
                binding.editorTitleTextView.text = "New Article"
            } else {
                binding.editorTitleTextView.text = "Edit Article"
                binding.titleTextInputEditText.setText(existing.title)
                binding.bodyTextInputEditText.setText(existing.body)

                selectedImageUris = existing.imageUris
                binding.imagesTextInputEditText.setText(
                    when (selectedImageUris.size) {
                        0 -> getString(R.string.upload_article_images)
                        1 -> getString(R.string.one_image_selected)
                        else -> getString(
                            R.string.multiple_images_selected,
                            selectedImageUris.size
                        )
                    }
                )
            }
        }

        binding.saveMaterialButton.setOnSingleClickListener {
            save(editingId)
        }
    }

    private fun copyImageToAppStorage(uri: Uri): String? {
        return runCatching {
            val imagesDirectory = File(requireContext().filesDir, "article_images")
            if (!imagesDirectory.exists()) {
                imagesDirectory.mkdirs()
            }

            val imageFile = File(
                imagesDirectory,
                "${UUID.randomUUID()}.jpg"
            )

            requireContext().contentResolver.openInputStream(uri).use { input ->
                requireNotNull(input) { "Unable to open selected image." }

                FileOutputStream(imageFile).use { output ->
                    input.copyTo(output)
                }
            }

            Uri.fromFile(imageFile).toString()
        }.getOrNull()
    }

    private fun save(editingId: Long?) {
        val title = binding.titleTextInputEditText.text
            ?.toString()
            .orEmpty()

        val body = binding.bodyTextInputEditText.text
            ?.toString()
            .orEmpty()

        val titleError = validateTitle(title)
        binding.titleTextInputLayout.error = titleError

        val bodyError = if (body.isBlank()) {
            "Write your article body first."
        } else {
            null
        }
        binding.bodyTextInputLayout.error = bodyError

        if (titleError != null || bodyError != null) return

        val chosenCategory =
            binding.categoryInputAutoCompleteTextView.text.toString()

        val category = ArticleRepository.categories
            .firstOrNull { it == chosenCategory }
            ?: ArticleRepository.categories.first()

        viewLifecycleOwner.lifecycleScope.launch {
            if (editingId == null) {
                ArticleRepository.addArticle(
                    category = category,
                    title = title,
                    body = body,
                    imageUris = selectedImageUris
                )
            } else {
                ArticleRepository.updateArticle(
                    id = editingId,
                    category = category,
                    title = title,
                    body = body,
                    imageUris = selectedImageUris
                )
            }

            parentFragmentManager.popBackStack()
        }
    }

    override fun onStart() {
        super.onStart()
        val activity = requireActivity() as MainActivity
        activity.setToolbarVisible(true)
        activity.showBackArrow(true)
    }

    override fun onStop() {
        super.onStop()
        val activity = requireActivity() as MainActivity
        activity.showBackArrow(false)
        activity.setToolbarVisible(false)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val ARG_ID = "article_id"
        private const val NO_ID = -1L

        fun newInstance(articleId: Long?): EditorFragment =
            EditorFragment().apply {
                arguments = Bundle().apply {
                    putLong(ARG_ID, articleId ?: NO_ID)
                }
            }
    }
}
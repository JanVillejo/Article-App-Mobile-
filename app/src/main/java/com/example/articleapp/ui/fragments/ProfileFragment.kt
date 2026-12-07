
package com.example.articleapp.ui.fragments

import android.graphics.Color
import android.os.Bundle
import android.text.InputType
import android.view.View
import android.widget.EditText
import android.widget.FrameLayout
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.articleapp.R
import com.example.articleapp.data.local.models.Article
import com.example.articleapp.data.repositories.ArticleRepository
import com.example.articleapp.databinding.FragmentProfileBinding
import com.example.articleapp.security.AuthStorage
import com.example.articleapp.ui.adapters.MyArticleAdapter
import com.example.articleapp.ui.main.MainActivity
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.launch

@AndroidEntryPoint
class ProfileFragment : Fragment(R.layout.fragment_profile) {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    @Inject
    lateinit var authStorage: AuthStorage

    private lateinit var adapter: MyArticleAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        _binding = FragmentProfileBinding.bind(view)

        val activity = requireActivity() as MainActivity

        adapter = MyArticleAdapter(
            onOpen = { article ->
                activity.openArticle(article.id)
            },
            onEdit = { article ->
                activity.openEditor(article.id)
            },
            onDelete = { article ->
                confirmDelete(article)
            }
        )

        binding.profileRecyclerView.adapter = adapter

        binding.myNewArticleButton.setOnClickListener {
            activity.openEditor(null)
        }

        binding.profileEditImageButton.setOnClickListener {
            showNameDialog()
        }

        loadProfileName()

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                ArticleRepository.getMyArticles().collect { mine ->

                    adapter.submitList(mine)

                    binding.myEmptyTextView.visibility =
                        if (mine.isEmpty()) View.VISIBLE else View.GONE
                }
            }
        }
    }

    // Load the registered user's name from AuthStorage
    private fun loadProfileName() {
        viewLifecycleOwner.lifecycleScope.launch {
            val user = authStorage.getUserBasicInfo()

            binding.profileNameTextView.text =
                user.name?.takeIf { it.isNotBlank() } ?: "Guest"
        }
    }

    private fun confirmDelete(article: Article) {
        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setTitle("Delete article?")
            .setMessage("\"${article.title}\" will be removed from your articles.")
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Delete") { _, _ ->
                viewLifecycleOwner.lifecycleScope.launch {
                    ArticleRepository.deleteArticle(article.id)
                }
            }
            .create()

        dialog.show()

        dialog.getButton(AlertDialog.BUTTON_NEGATIVE)
            .setTextColor(Color.BLACK)

        dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            .setTextColor(Color.BLACK)
    }

    private fun showNameDialog() {
        val input = EditText(requireContext()).apply {
            inputType =
                InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_WORDS

            setText(binding.profileNameTextView.text)
            setSelection(text.length)
        }

        val padding = (24 * resources.displayMetrics.density).toInt()

        val container = FrameLayout(requireContext()).apply {
            setPadding(padding, padding / 2, padding, 0)
            addView(input)
        }

        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setTitle("Your name")
            .setView(container)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Save") { _, _ ->

                val name = input.text.toString().trim()

                if (name.isNotEmpty()) {
                    viewLifecycleOwner.lifecycleScope.launch {

                        val user = authStorage.getUserBasicInfo()

                        authStorage.setUserBasicInfo(
                            user.copy(name = name)
                        )

                        binding.profileNameTextView.text = name
                    }
                }
            }
            .create()

        dialog.show()

        dialog.getButton(AlertDialog.BUTTON_NEGATIVE)
            .setTextColor(Color.BLACK)

        dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            .setTextColor(Color.BLACK)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

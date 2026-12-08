package com.example.articleapp.ui.fragments

import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.text.InputType
import android.view.View
import android.widget.EditText
import android.widget.FrameLayout
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import coil.load
import com.example.articleapp.R
import com.example.articleapp.data.local.models.Article
import com.example.articleapp.data.repositories.ArticleRepository
import com.example.articleapp.databinding.FragmentProfileBinding
import com.example.articleapp.security.AuthStorage
import com.example.articleapp.ui.adapters.MyArticleAdapter
import com.example.articleapp.ui.main.MainActivity
import com.example.articleapp.utils.setOnSingleClickListener
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.launch
import android.widget.PopupMenu

@AndroidEntryPoint
class ProfileFragment : Fragment(R.layout.fragment_profile) {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    @Inject
    lateinit var authStorage: AuthStorage

    private lateinit var adapter: MyArticleAdapter

    private val profileImagePicker = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let { selected ->
            runCatching {
                requireContext().contentResolver.takePersistableUriPermission(
                    selected,
                    android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }

            requireContext()
                .getSharedPreferences("profile_preferences", 0)
                .edit()
                .putString("profile_image_uri", selected.toString())
                .apply()

            binding.profileImageView.load(selected) {
                placeholder(R.drawable.img_my_profile)
                error(R.drawable.img_my_profile)
            }
        }
    }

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

        binding.myNewArticleButton.setOnSingleClickListener {
            activity.openEditor(null)
        }

        binding.profileEditImageButton.setOnSingleClickListener {
            showNameDialog()
        }

        binding.profileImageView.setOnSingleClickListener {
            profileImagePicker.launch(arrayOf("image/*"))
        }

        binding.profileImageView.contentDescription =
            "Tap to change profile picture"

        binding.profileMenuImageButton.setOnSingleClickListener {
            PopupMenu(
                requireContext(),
                binding.profileMenuImageButton
            ).apply {
                menuInflater.inflate(R.menu.profile_menu, menu)

                setOnMenuItemClickListener { item ->
                    when (item.itemId) {
                        R.id.menu_show_deleted_articles -> {
                            activity.openDeletedArticles()
                            true
                        }

                        R.id.menu_sign_out -> {
                            val dialog = MaterialAlertDialogBuilder(requireContext())
                                .setTitle("Sign out?")
                                .setMessage("Are you sure you want to sign out?")
                                .setNegativeButton("Cancel", null)
                                .setPositiveButton("Sign out") { _, _ ->
                                    activity.signOut()
                                }
                                .create()

                            dialog.show()

                            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                                .setTextColor(Color.BLACK)

                            dialog.getButton(AlertDialog.BUTTON_NEGATIVE)
                                .setTextColor(Color.BLACK)

                            true
                        }

                        else -> false
                    }
                }

            }.show()
        }

        loadProfileName()
        loadProfilePicture()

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

    private fun loadProfileName() {
        viewLifecycleOwner.lifecycleScope.launch {
            val user = authStorage.getUserBasicInfo()

            val displayName = user.name
                ?.takeIf { it.isNotBlank() }
                ?: user.username
                    ?.takeIf { it.isNotBlank() }
                ?: user.email
                    ?.substringBefore("@")
                    ?.takeIf { it.isNotBlank() }
                ?: "Reader"

            binding.profileNameTextView.text = displayName
            ArticleRepository.setProfileName(displayName)
        }
    }

    private fun loadProfilePicture() {
        viewLifecycleOwner.lifecycleScope.launch {
            val preferences = requireContext()
                .getSharedPreferences("profile_preferences", 0)

            val savedUri = preferences.getString("profile_image_uri", null)

            if (!savedUri.isNullOrBlank()) {
                binding.profileImageView.load(Uri.parse(savedUri)) {
                    placeholder(R.drawable.img_my_profile)
                    error(R.drawable.img_my_profile)
                }
                return@launch
            }

            val avatar = authStorage.getUserAvatarInfo()

            val remoteAvatar = avatar.thumbnail
                ?.takeIf { it.isNotBlank() }
                ?: avatar.original?.takeIf { it.isNotBlank() }

            if (remoteAvatar.isNullOrBlank()) {
                binding.profileImageView.setImageResource(
                    R.drawable.img_my_profile
                )
            } else {
                preferences.edit()
                    .putString("profile_image_remote", remoteAvatar)
                    .apply()

                binding.profileImageView.load(remoteAvatar) {
                    placeholder(R.drawable.img_my_profile)
                    error(R.drawable.img_my_profile)
                }
            }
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
                        ArticleRepository.setProfileName(name)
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
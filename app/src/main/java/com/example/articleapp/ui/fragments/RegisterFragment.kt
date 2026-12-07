package com.example.articleapp.ui.fragments

import android.os.Bundle
import android.util.Log
import android.util.Patterns
import android.view.View
import android.widget.EditText
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.articleapp.R
import com.example.articleapp.data.repositories.auth.request.RegisterRequest
import com.example.articleapp.databinding.FragmentRegisterBinding
import com.example.articleapp.ui.auth.viewmodel.LoginViewModel
import com.example.articleapp.ui.auth.viewmodel.LoginViewState
import com.example.articleapp.ui.main.MainActivity
import com.example.articleapp.utils.PopupErrorState
import com.example.articleapp.utils.dialog.CommonDialog
import com.example.articleapp.utils.dialog.CommonsErrorDialog
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class RegisterFragment : Fragment(R.layout.fragment_register) {

    private var _binding: FragmentRegisterBinding? = null
    private val binding get() = _binding!!
    private var isSubmitting = false

    private val viewModel: LoginViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentRegisterBinding.bind(view)
        childFragmentManager.setFragmentResultListener(
            KEY_SUCCESS,
            viewLifecycleOwner
        ) { _, _ ->
            (requireActivity() as MainActivity).openLogInFromRegister()
        }

        observeRegister()

        binding.backImageButton.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        binding.requirementsTextView.setOnClickListener {
            showRequirements()
        }

        binding.getStartedButton.setOnClickListener {
            createAccount()
        }
    }

    private fun observeRegister() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.loginStateFlow.collect { state ->
                    handleViewState(state)
                }
            }
        }
    }

    private fun handleViewState(state: LoginViewState) {
        when (state) {
            LoginViewState.Idle -> {
                CommonDialog.dismissLoading(childFragmentManager)
                isSubmitting = false
                binding.getStartedButton.isEnabled = true
            }

            LoginViewState.Loading -> {
                isSubmitting = true
                binding.getStartedButton.isEnabled = false
                CommonDialog.showLoading(childFragmentManager, getString(R.string.registering))
            }

            is LoginViewState.RegisterSuccess -> {
                Log.d("RegisterFragment", "Registration successful.")
                CommonDialog.dismissLoading(childFragmentManager)
                CommonDialog.openDialog(
                    childFragmentManager,
                    isCancelable = false,
                    titles = getString(R.string.register_success_title),
                    message = state.message.ifBlank { getString(R.string.register_success_msg) },
                    buttonText = getString(R.string.go_to_login),
                    requestKey = KEY_SUCCESS
                )
                viewModel.consumeState()
            }

            is LoginViewState.PopupError -> {
                CommonDialog.dismissLoading(childFragmentManager)
                showRegistrationFailed(state)
                viewModel.consumeState()
            }

            LoginViewState.Success -> Unit
        }
    }

    private fun showRegistrationFailed(state: LoginViewState.PopupError) {
        val isNetwork = state.errorCode == PopupErrorState.NetworkError

        val title = getString(
            if (isNetwork) R.string.dialog_no_connection_title else R.string.register_failed_title
        )

        val message = if (isNetwork) {
            getString(R.string.common_network_msg)
        } else {
            val reason = state.message.ifBlank {
                getString(R.string.common_something_went_wrong_msg)
            }
            "$reason\n\n${getString(R.string.register_try_again)}"
        }

        CommonsErrorDialog.openDialog(
            childFragmentManager,
            title = title,
            message = message
        )
    }

    private fun showRequirements() {
        CommonsErrorDialog.openDialog(
            childFragmentManager,
            title = getString(R.string.register_hint_title),
            message = getString(R.string.register_hint_msg),
            iconRes = R.drawable.ic_info
        )
    }

    private fun createAccount() {
        if (isSubmitting) return
        val firstName = binding.firstNameEditText.text.toString().trim()
        val lastName = binding.lastNameEditText.text.toString().trim()
        val middleName = binding.middleNameEditText.text.toString().trim()
        val username = binding.usernameEditText.text.toString().trim()
        val email = binding.emailEditText.text.toString().trim()
        val password = binding.passwordEditText.text.toString()

        if (firstName.isEmpty()) {
            showError(binding.firstNameEditText, "Enter your first name.")
            return
        }

        if (lastName.isEmpty()) {
            showError(binding.lastNameEditText, "Enter your last name.")
            return
        }

        if (username.isEmpty()) {
            showError(binding.usernameEditText, "Choose a username for your account.")
            return
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            showError(
                binding.emailEditText,
                "Enter a valid email address, for example name@example.com."
            )
            return
        }

        if (password.length < MIN_PASSWORD_LENGTH) {
            showError(
                binding.passwordEditText,
                "Your password must be at least $MIN_PASSWORD_LENGTH characters long."
            )
            return
        }

        val request = RegisterRequest(
            firstname = firstName,
            lastname = lastName,
            middlename = middleName,
            username = username,
            email = email,
            password = password
        )

        isSubmitting = true
        binding.getStartedButton.isEnabled = false
        viewModel.doRegister(request)
    }

    private fun showError(field: EditText, message: String) {
        field.error = message
        CommonsErrorDialog.openDialog(
            childFragmentManager,
            title = getString(R.string.dialog_check_details_title),
            message = message
        ) {
            field.requestFocus()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val MIN_PASSWORD_LENGTH = 6
        private const val KEY_SUCCESS = "register_success"
    }
}

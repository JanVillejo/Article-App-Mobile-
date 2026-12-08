package com.example.articleapp.ui.fragments

import android.os.Bundle
import android.view.View
import android.widget.EditText
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.articleapp.R
import com.example.articleapp.data.repositories.auth.request.LoginRequest
import com.example.articleapp.databinding.FragmentLoginBinding
import com.example.articleapp.ui.auth.viewmodel.LoginViewModel
import com.example.articleapp.ui.auth.viewmodel.LoginViewState
import com.example.articleapp.ui.main.MainActivity
import com.example.articleapp.utils.PopupErrorState
import com.example.articleapp.utils.dialog.CommonDialog
import com.example.articleapp.utils.dialog.CommonsErrorDialog
import com.example.articleapp.utils.OnSingleClickListener
import com.example.articleapp.utils.setOnSingleClickListener
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class LoginFragment : Fragment(R.layout.fragment_login) {

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!

    private val viewModel: LoginViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentLoginBinding.bind(view)
        binding.backImageButton.setOnSingleClickListener { parentFragmentManager.popBackStack() }
        binding.loginHelpTextView.setOnSingleClickListener { showLoginHelp() }
        binding.logInMaterialButton.setOnSingleClickListener { logIn() }
        observeLogin()
    }

    private fun logIn() {
        val email = binding.emailEditText.text.toString().trim()
        val password = binding.passwordEditText.text.toString()

        if (email.isEmpty()) {
            showError(binding.emailEditText, "Enter the email you signed up with.")
            return
        }

        if (password.isEmpty()) {
            showError(binding.passwordEditText, "Enter your password.")
            return
        }

        val request = LoginRequest(
            email = email,
            password = password
        )

        viewModel.doLogin(request)
    }

    private fun observeLogin() {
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
                binding.logInMaterialButton.isEnabled = true
            }

            LoginViewState.Loading -> {
                binding.logInMaterialButton.isEnabled = false
                CommonDialog.showLoading(childFragmentManager, getString(R.string.logging_in))
            }

            LoginViewState.Success -> {
                CommonDialog.dismissLoading(childFragmentManager)
                binding.logInMaterialButton.isEnabled = true
                viewModel.consumeState()
                (requireActivity() as MainActivity).onAuthSuccess()
            }

            is LoginViewState.PopupError -> {
                CommonDialog.dismissLoading(childFragmentManager)
                binding.logInMaterialButton.isEnabled = true
                showLoginFailed(state)
                viewModel.consumeState()
            }

            is LoginViewState.RegisterSuccess -> Unit
        }
    }

    private fun showLoginFailed(state: LoginViewState.PopupError) {
        val isNetwork = state.errorCode == PopupErrorState.NetworkError

        val title = getString(
            if (isNetwork) R.string.dialog_no_connection_title else R.string.login_failed_title
        )

        val message = if (isNetwork) {
            getString(R.string.common_network_msg)
        } else {
            val reason = state.message.ifBlank {
                getString(R.string.common_something_went_wrong_msg)
            }
            "$reason\n\n${getString(R.string.login_try_again)}"
        }

        CommonsErrorDialog.openDialog(
            childFragmentManager,
            title = title,
            message = message
        )
    }

    private fun showLoginHelp() {
        CommonsErrorDialog.openDialog(
            childFragmentManager,
            title = getString(R.string.login_hint_title),
            message = getString(R.string.login_hint_msg),
            iconRes = R.drawable.ic_info
        )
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
}

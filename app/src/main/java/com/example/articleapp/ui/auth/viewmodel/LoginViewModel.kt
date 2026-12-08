package com.example.articleapp.ui.auth.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.articleapp.data.repositories.auth.AuthRepository
import com.example.articleapp.data.model.ErrorsData
import com.example.articleapp.data.repositories.auth.request.LoginRequest
import com.example.articleapp.data.repositories.auth.request.RegisterRequest
import com.example.articleapp.data.repositories.base.ApiResult
import com.example.articleapp.utils.toPopupErrorState
import com.example.articleapp.utils.PopupErrorState
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _loginStateFlow =
        MutableStateFlow<LoginViewState>(LoginViewState.Idle)

    val loginStateFlow: StateFlow<LoginViewState> =
        _loginStateFlow.asStateFlow()

    fun consumeState() {
        _loginStateFlow.value = LoginViewState.Idle
    }

    private fun ApiResult.Error.toReasonMessage(): String {
        val reasons = fieldErrors?.toReasons().orEmpty()
        return if (reasons.isEmpty()) message else reasons.joinToString("\n")
    }

    private fun ErrorsData.toReasons(): List<String> = listOf(
        "First name" to firstname,
        "Middle name" to middlename,
        "Last name" to lastname,
        "Username" to username,
        "Email" to email,
        "Password" to password
    ).flatMap { (label, messages) ->
        messages.orEmpty().map { "$label: $it" }
    }

    fun doLogin(request: LoginRequest) {
        viewModelScope.launch {
            _loginStateFlow.emit(LoginViewState.Loading)

            when (val result = authRepository.doLogin(request)) {

                is ApiResult.Success -> {
                    if (result.data.status == true &&
                        !result.data.token.isNullOrBlank()
                    ) {
                        _loginStateFlow.emit(LoginViewState.Success)
                    } else {
                        _loginStateFlow.emit(
                            LoginViewState.PopupError(
                                PopupErrorState.UnknownError,
                                result.data.msg ?: "Login failed."
                            )
                        )
                    }
                }

                is ApiResult.Error -> {
                    _loginStateFlow.emit(
                        LoginViewState.PopupError(
                            result.kind.toPopupErrorState(),
                            result.toReasonMessage()
                        )
                    )
                }
            }
        }
    }

    fun doRegister(request: RegisterRequest) {
        viewModelScope.launch {
            _loginStateFlow.emit(LoginViewState.Loading)

            when (val result = authRepository.doRegister(request)) {

                is ApiResult.Success -> {
                    if (result.data.status == true) {
                        _loginStateFlow.emit(
                            LoginViewState.RegisterSuccess(
                                result.data.msg ?: "Registration successful."
                            )
                        )
                    } else {
                        _loginStateFlow.emit(
                            LoginViewState.PopupError(
                                PopupErrorState.UnknownError,
                                result.data.msg ?: "Registration failed."
                            )
                        )
                    }
                }

                is ApiResult.Error -> {
                    _loginStateFlow.emit(
                        LoginViewState.PopupError(
                            result.kind.toPopupErrorState(),
                            result.toReasonMessage()
                        )
                    )
                }
            }
        }
    }
}


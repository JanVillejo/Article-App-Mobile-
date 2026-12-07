package com.example.articleapp.ui.auth.viewmodel

import com.example.articleapp.utils.PopupErrorState

sealed class LoginViewState {
    object Idle : LoginViewState()
    object Loading : LoginViewState()
    object Success : LoginViewState()

    data class RegisterSuccess(
        val message: String = ""
    ) : LoginViewState()

    data class PopupError(
        val errorCode: PopupErrorState,
        val message: String = ""
    ) : LoginViewState()
}

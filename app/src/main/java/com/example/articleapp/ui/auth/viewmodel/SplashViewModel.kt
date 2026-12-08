package com.example.articleapp.ui.auth.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.articleapp.data.repositories.auth.AuthRepository
import com.example.articleapp.data.repositories.auth.request.RegisterRequest
import com.example.articleapp.data.repositories.base.ApiResult
import com.example.articleapp.utils.toPopupErrorState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val authRepository: AuthRepository
): ViewModel() {

    private val _splashStateFlow = MutableStateFlow<SplashViewState>(SplashViewState.Idle)

    val splashStateFlow: StateFlow<SplashViewState> = _splashStateFlow.asStateFlow()

    fun doRefreshToken() {
        viewModelScope.launch {
            _splashStateFlow.emit(SplashViewState.Loading)
            when (val result = authRepository.doRefreshToken()) {
                is ApiResult.Success -> _splashStateFlow.emit(
                    SplashViewState.SuccessRefreshToken(result.data.status ?: false)
                )
                is ApiResult.Error -> _splashStateFlow.emit(
                    SplashViewState.PopupError(result.kind.toPopupErrorState(), result.message)
                )
            }
        }
    }
}

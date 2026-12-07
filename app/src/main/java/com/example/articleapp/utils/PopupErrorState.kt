package com.example.articleapp.utils

import com.example.articleapp.data.repositories.base.ApiErrorKind


enum class PopupErrorState {
    NetworkError,
    UnknownError,
    HttpError,
    SessionError,
    ValidationError
}

fun ApiErrorKind.toPopupErrorState(): PopupErrorState = when (this) {
    ApiErrorKind.NETWORK -> PopupErrorState.NetworkError
    ApiErrorKind.HTTP -> PopupErrorState.HttpError
    ApiErrorKind.UNKNOWN -> PopupErrorState.UnknownError
}
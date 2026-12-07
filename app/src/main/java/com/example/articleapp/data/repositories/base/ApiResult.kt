package com.example.articleapp.data.repositories.base

import com.example.articleapp.data.model.ErrorsData

/**
 * Uniform result of a repositories call to the backend, produced once at the repositories
 * boundary (see docs/guide/architecture-scalability.md) instead of every ViewModel
 * checking a nullable `response.status == true`.
 */
sealed interface ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>
    data class Error(
        val message: String,
        val kind: ApiErrorKind = ApiErrorKind.UNKNOWN,
        val code: String? = null,
        val hasFieldErrors: Boolean = false,
        val fieldErrors: ErrorsData? = null
    ) : ApiResult<Nothing>
}

/** Lets a ViewModel pick error copy/UI (e.g. a network-specific popup) without inspecting exception types itself. */
enum class ApiErrorKind { NETWORK, HTTP, UNKNOWN }

inline fun <T> ApiResult<T>.onSuccess(action: (T) -> Unit): ApiResult<T> {
    if (this is ApiResult.Success) action(data)
    return this
}

inline fun <T> ApiResult<T>.onError(action: (ApiResult.Error) -> Unit): ApiResult<T> {
    if (this is ApiResult.Error) action(this)
    return this
}

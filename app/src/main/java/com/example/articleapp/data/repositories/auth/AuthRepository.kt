package com.example.articleapp.data.repositories.auth

import com.example.articleapp.data.repositories.auth.response.LoginResponse
import com.example.articleapp.data.repositories.auth.request.LoginRequest
import com.example.articleapp.data.repositories.auth.request.RegisterRequest
import com.example.articleapp.data.repositories.auth.response.UserData
import com.example.articleapp.data.repositories.base.ApiResult
import com.example.articleapp.data.repositories.base.safeApiCall
import com.example.articleapp.security.AuthStorage
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.example.articleapp.data.repositories.base.onSuccess
import com.example.articleapp.data.repositories.base.response.GeneralResponse
import javax.inject.Inject

class AuthRepository @Inject constructor(
    private val authRemoteDataSource: AuthRemoteDataSource,
    private val authStorage: AuthStorage,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) {
    suspend fun doLogin(request: LoginRequest): ApiResult<LoginResponse> =
        withContext(ioDispatcher) {
            safeApiCall { authRemoteDataSource.doLogin(request = request) }
                .onSuccess { response ->
                    if (response.status == true && !response.token.isNullOrBlank()) {
                        authStorage.setAccessToken(response.token)
                        authStorage.setUserBasicInfo(response.data ?: UserData())
                    }
                }
        }

    suspend fun doRegister(request: RegisterRequest): ApiResult<GeneralResponse> =
        withContext(ioDispatcher) {
            safeApiCall {
                authRemoteDataSource.doRegister(request = request)
            }
        }

    suspend fun doRefreshToken(): ApiResult<GeneralResponse> =
        withContext(ioDispatcher) {
        safeApiCall { authRemoteDataSource.doRefreshToken() }
            .onSuccess { response -> authStorage.setAccessToken(response.token.orEmpty()) }
    }

    suspend fun doLogout(): ApiResult<GeneralResponse> = withContext(ioDispatcher) {
        // Local session is cleared even if the server call fails or is cancelled.
        try {
            safeApiCall { authRemoteDataSource.doLogout() }
        } finally {
            authStorage.clearAll()
        }
    }

}

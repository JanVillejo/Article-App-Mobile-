package com.example.articleapp.data.repositories.auth

import com.example.articleapp.data.repositories.auth.request.LoginRequest
import com.example.articleapp.data.repositories.auth.request.RegisterRequest
import com.example.articleapp.data.repositories.auth.response.LoginResponse
import com.example.articleapp.data.repositories.auth.response.LogoutResponse
import com.example.articleapp.data.repositories.base.response.GeneralResponse
import retrofit2.HttpException
import java.net.HttpURLConnection
import javax.inject.Inject

class AuthRemoteDataSource @Inject constructor(private val authService: AuthService)  {
    suspend fun doLogin(request: LoginRequest): LoginResponse {
        //val request = LoginRequest(email, password)
        val response = authService.doLogin(request)

        if (response.code() != HttpURLConnection.HTTP_OK) {
            throw HttpException(response)
        }

        return response.body() ?: throw NullPointerException("Response data is empty")
    }

    suspend fun doRegister(request: RegisterRequest): GeneralResponse {
        val response = authService.doRegister(request)
        if (!response.isSuccessful) {
            throw HttpException(response)
        }

        return response.body() ?: throw NullPointerException("Response data is empty")
    }

    suspend fun doRefreshToken(): GeneralResponse{
        val response = authService.doRefreshToken()

        if (response.code() != HttpURLConnection.HTTP_OK) {
            throw HttpException(response)
        }

        return response.body() ?: throw NullPointerException("Response data is empty")
    }

    suspend fun doLogout(): GeneralResponse {
        val response = authService.doLogout()

        if (response.code() != HttpURLConnection.HTTP_OK) {
            throw HttpException(response)
        }

        return response.body() ?: throw NullPointerException("Response data is empty")
    }

}
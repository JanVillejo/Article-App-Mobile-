package com.example.articleapp.data.repositories.auth

import com.example.articleapp.data.repositories.auth.request.LoginRequest
import com.example.articleapp.data.repositories.auth.request.RegisterRequest
import com.example.articleapp.data.repositories.auth.response.LoginResponse
import com.example.articleapp.data.repositories.base.response.GeneralResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthService {
    @POST("/api/auth/login.json")
    suspend fun doLogin(@Body request: LoginRequest): Response<LoginResponse>

    @POST("/api/auth/register.json")
    suspend fun doRegister(@Body request: RegisterRequest): Response<GeneralResponse>

    @POST("/api/auth/refresh-token.json")
    suspend fun doRefreshToken(): Response<GeneralResponse>

    @POST("/api/auth/logout.json")
    suspend fun doLogout(): Response<GeneralResponse>

}
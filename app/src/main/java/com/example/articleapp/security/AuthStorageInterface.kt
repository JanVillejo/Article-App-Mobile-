package com.example.articleapp.security

import com.example.articleapp.data.repositories.auth.response.UserData
import com.example.articleapp.data.repositories.base.response.AvatarBaseResponse
import com.example.articleapp.data.repositories.base.response.DateBaseResponse

interface AuthStorage {
    suspend fun setAccessToken(token: String)
    suspend fun getAccessToken(): String
    suspend fun isLoggedIn(): Boolean
    suspend fun resetToken()

    suspend fun setUserBasicInfo(user: UserData)
    suspend fun getUserBasicInfo(): UserData

    suspend fun setUserDateInfo(dateInfo: DateBaseResponse)
    suspend fun getUserDateInfo(): DateBaseResponse

    suspend fun setUserAvatarInfo(avatarInfo: AvatarBaseResponse)
    suspend fun getUserAvatarInfo(): AvatarBaseResponse

    suspend fun clearAll()
}

package com.example.articleapp.data.repositories.auth.response

import androidx.annotation.Keep
import com.example.articleapp.data.repositories.base.response.AvatarBaseResponse
import com.example.articleapp.data.repositories.base.response.DateBaseResponse

@Keep
data class UserData(
    val avatar: AvatarBaseResponse? = null,
    val date_created: DateBaseResponse? = null,
    val email: String? = null,
    val firstname: String? = null,
    val lastname: String? = null,
    val middlename: String? = null,
    val name: String? = null,
    val user_id: Int? = null,
    val username: String? = null
)
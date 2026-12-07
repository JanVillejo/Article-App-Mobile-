package com.example.articleapp.data.repositories.auth.response


import androidx.annotation.Keep

@Keep
data class LoginResponse(
    val `data`: UserData? = null,
    val msg: String? = null,
    val status: Boolean? = null,
    val status_code: String? = null,
    val token: String? = null,
    val token_type: String? = null
)

@Keep
data class LogoutResponse(
    val meta: Meta?,
    val msg: String?,
    val status: Boolean?,
    val status_code: String?
)

@Keep
data class Meta(
    val copyright: String?,
    val authors: List<String>?,
    val jsonapi: JsonApi?
)

@Keep
data class JsonApi(
    val version: String?,
    val build: String?
)
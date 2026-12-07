package com.example.articleapp.data.repositories.base.response

import android.os.Parcelable
import androidx.annotation.Keep
import kotlinx.parcelize.Parcelize

@Keep
@Parcelize
data class Meta(
    var authors: List<String>? = null,
    var copyright: String? = null,
    var jsonapi: Jsonapi? = null
): Parcelable
@Keep
@Parcelize
data class Jsonapi(
    var build: String? = null,
    var version: String? = null
): Parcelable
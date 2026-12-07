package com.example.articleapp.data.repositories.base.response

import android.os.Parcelable
import androidx.annotation.Keep
import kotlinx.parcelize.Parcelize

@Keep
@Parcelize
data class QrValue(
    var name: String? = null,
    var signature: String? = null,
    var type: String? = null,
    var value: String? = null
): Parcelable

package com.example.articleapp.data.repositories.base.response

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName

@Keep
data class DateBaseResponse(
    @SerializedName("date_db")
    val date_db: String? = null,

    @SerializedName("date_only")
    val date_only: String? = null,

    @SerializedName("datetime_ph")
    val datetime_ph: String? = null,

    @SerializedName("date_only_ph")
    val date_only_ph: String? = null,

    @SerializedName("time_passed")
    val time_passed: String? = null,

    @SerializedName("timestamp")
    val timestamp: String? = null,

    @SerializedName("iso_format")
    val iso_format: String? = null,

    @SerializedName("month_year")
    val month_year: String? = null
)
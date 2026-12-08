package com.example.articleapp.data.local

import androidx.room.TypeConverter

class Converters {
    @TypeConverter
    fun fromImageUris(uris: List<String>): String =
        uris.joinToString("|||")

    @TypeConverter
    fun toImageUris(value: String): List<String> =
        if (value.isBlank()) emptyList() else value.split("|||")
}
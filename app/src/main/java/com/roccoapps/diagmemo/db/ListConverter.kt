package com.roccoapps.diagmemo.db

import androidx.room.TypeConverter

// Room non salva List<String> nativamente: la serializziamo con un
// separatore che non compare mai nei nostri testi tecnici.
class ListConverter {
    private val sep = "|||"

    @TypeConverter
    fun fromList(list: List<String>): String = list.joinToString(sep)

    @TypeConverter
    fun toList(data: String): List<String> =
        if (data.isEmpty()) emptyList() else data.split(sep)
}

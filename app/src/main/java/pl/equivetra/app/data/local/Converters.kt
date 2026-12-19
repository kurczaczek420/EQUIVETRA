package pl.equivetra.app.data.local

import androidx.room.TypeConverter
import org.json.JSONArray

/** Serializes user-entered string lists without adding bundled records. */
class Converters {
    @TypeConverter
    fun fromStringList(values: List<String>): String =
        JSONArray().apply { values.forEach { put(it) } }.toString()

    @TypeConverter
    fun toStringList(value: String): List<String> {
        val array = JSONArray(value)
        return (0 until array.length()).map { array.getString(it) }
    }
}

// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.k4wai1.instantquiz.data

import androidx.room.TypeConverter
import org.json.JSONArray

class Converters {

    @TypeConverter
    fun fromPaths(paths: List<String>): String {
        val array = JSONArray()
        paths.forEach { array.put(it) }
        return array.toString()
    }

    @TypeConverter
    fun toPaths(value: String): List<String> {
        return try {
            val array = JSONArray(value)
            buildList {
                for (index in 0 until array.length()) {
                    val path = array.optString(index)
                    if (path.isNotBlank()) add(path)
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }
}

// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.k4wai1.instantquiz.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object DateFormatter {

    fun format(epochMs: Long, language: String): String {
        val locale = when (language) {
            "es" -> Locale("es", "ES")
            "en" -> Locale.US
            else -> Locale.getDefault()
        }
        val pattern = if (locale.language == "es") "EEEE, dd/MM/yyyy" else "EEEE, MM/dd/yyyy"
        val text = SimpleDateFormat(pattern, locale).format(Date(epochMs))
        return text.replaceFirstChar { char ->
            if (char.isLowerCase()) char.titlecase(locale) else char.toString()
        }
    }
}

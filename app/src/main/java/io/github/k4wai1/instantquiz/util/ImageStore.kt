// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.k4wai1.instantquiz.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.UUID

object ImageStore {

    fun saveUri(context: Context, uri: Uri): File? {
        return try {
            val dir = File(context.filesDir, "images").apply { mkdirs() }
            val target = File(dir, "img_${UUID.randomUUID()}.jpg")
            context.contentResolver.openInputStream(uri)?.use { input ->
                target.outputStream().use { output -> input.copyTo(output) }
            }
            target.takeIf { it.exists() && it.length() > 0 }
        } catch (_: Exception) {
            null
        }
    }

    fun saveBitmap(context: Context, bitmap: Bitmap): File? {
        return try {
            val dir = File(context.filesDir, "images").apply { mkdirs() }
            val target = File(dir, "img_${UUID.randomUUID()}.jpg")
            target.outputStream().use { output ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 85, output)
            }
            target
        } catch (_: Exception) {
            null
        }
    }

    fun toDataUrl(file: File): String? {
        return try {
            val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(file.absolutePath, options)
            var sample = 1
            while (options.outWidth / sample > 2560 || options.outHeight / sample > 2560) {
                sample *= 2
            }
            val decodeOptions = BitmapFactory.Options().apply { inSampleSize = sample }
            val decoded = BitmapFactory.decodeFile(file.absolutePath, decodeOptions) ?: return null
            val longest = maxOf(decoded.width, decoded.height)
            val scaled = if (longest > 1280) {
                val ratio = 1280f / longest
                Bitmap.createScaledBitmap(
                    decoded,
                    (decoded.width * ratio).toInt().coerceAtLeast(1),
                    (decoded.height * ratio).toInt().coerceAtLeast(1),
                    true
                )
            } else {
                decoded
            }
            val bytes = ByteArrayOutputStream()
            scaled.compress(Bitmap.CompressFormat.JPEG, 80, bytes)
            if (scaled !== decoded) scaled.recycle()
            decoded.recycle()
            "data:image/jpeg;base64," + Base64.encodeToString(bytes.toByteArray(), Base64.NO_WRAP)
        } catch (_: Exception) {
            null
        }
    }
}

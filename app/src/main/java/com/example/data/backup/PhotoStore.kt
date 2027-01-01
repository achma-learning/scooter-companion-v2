package com.example.data.backup

import android.content.Context
import android.util.Base64
import java.io.File

/** The owner's scooter photo: one small JPEG in app storage, carried inside the save file. */
class PhotoStore(context: Context) {
    private val file = File(context.filesDir, "scooter-photo.jpg")

    fun path(): File? = file.takeIf { it.exists() }

    fun toBase64(): String = path()?.let { Base64.encodeToString(it.readBytes(), Base64.NO_WRAP) }.orEmpty()

    /** Null for no photo; throws on a damaged one, so call it before replacing anything. */
    fun decode(base64: String): ByteArray? = if (base64.isBlank()) null else Base64.decode(base64, Base64.DEFAULT)

    fun replace(jpeg: ByteArray?) {
        if (jpeg == null) file.delete() else file.writeBytes(jpeg)
    }
}

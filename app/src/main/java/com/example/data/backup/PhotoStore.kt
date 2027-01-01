package com.example.data.backup

import android.content.Context
import android.util.Base64
import java.io.File

/** The owner's scooter photo: one small JPEG in app storage, carried inside the save file. */
class PhotoStore(context: Context) {
    private val file = File(context.filesDir, "scooter-photo.jpg")

    fun path(): File? = file.takeIf { it.exists() }

    fun toBase64(): String = path()?.let { Base64.encodeToString(it.readBytes(), Base64.NO_WRAP) }.orEmpty()

    /** Null for no photo; throws on a damaged, oversized, or non-image payload so call before replacing anything. */
    fun decode(base64: String): ByteArray? {
        if (base64.isBlank()) return null
        require(base64.length <= MAX_BASE64_CHARS) { "Photo payload exceeds size limit" }
        val bytes = Base64.decode(base64, Base64.DEFAULT)
        require(bytes.size in MIN_PHOTO_BYTES..MAX_PHOTO_BYTES) { "Decoded photo size out of bounds" }
        require(isSupportedImageHeader(bytes)) { "Unsupported image format" }
        return bytes
    }

    fun replace(jpeg: ByteArray?) {
        if (jpeg == null) {
            file.delete()
        } else {
            val tmp = File(file.parentFile, "scooter-photo.jpg.tmp")
            tmp.writeBytes(jpeg)
            if (!tmp.renameTo(file)) {
                file.writeBytes(jpeg)
                tmp.delete()
            }
        }
    }

    companion object {
        const val MIN_PHOTO_BYTES = 12
        const val MAX_PHOTO_BYTES = 5 * 1024 * 1024
        const val MAX_BASE64_CHARS = 7_000_000

        fun isSupportedImageHeader(bytes: ByteArray): Boolean {
            if (bytes.size < MIN_PHOTO_BYTES) return false
            val isJpeg = bytes[0] == 0xFF.toByte() &&
                bytes[1] == 0xD8.toByte() &&
                bytes[2] == 0xFF.toByte()
            val isPng = bytes[0] == 0x89.toByte() &&
                bytes[1] == 0x50.toByte() &&
                bytes[2] == 0x4E.toByte() &&
                bytes[3] == 0x47.toByte()
            val isWebp = bytes[0] == 'R'.code.toByte() &&
                bytes[1] == 'I'.code.toByte() &&
                bytes[2] == 'F'.code.toByte() &&
                bytes[3] == 'F'.code.toByte() &&
                bytes[8] == 'W'.code.toByte() &&
                bytes[9] == 'E'.code.toByte() &&
                bytes[10] == 'B'.code.toByte() &&
                bytes[11] == 'P'.code.toByte()
            return isJpeg || isPng || isWebp
        }
    }
}

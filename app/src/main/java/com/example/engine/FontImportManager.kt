package com.example.engine

import android.content.Context
import android.graphics.Typeface
import android.net.Uri
import android.provider.OpenableColumns
import androidx.compose.ui.text.font.FontFamily
import com.example.ui.theme.KeyboardFontId
import com.example.ui.theme.resolveBuiltInFontFamily
import java.io.File
import java.io.FileOutputStream

/**
 * Zero-permission SAF font importer. Validates TTF/OTF/TTC magic bytes before storing
 * under internal filesDir/custom_fonts/ and keeps at most one custom Typeface in RAM.
 */
object FontImportManager {

    private var cachedPath: String? = null
    private var cachedFamily: FontFamily? = null

    data class ImportedFont(val path: String, val displayName: String)

    fun importFont(context: Context, uri: Uri): Result<ImportedFont> {
        return try {
            val resolver = context.contentResolver
            val bytes = resolver.openInputStream(uri)?.use { input ->
                val maxBytes = 8 * 1024 * 1024 // 8 MB safety limit
                val data = input.readBytes()
                if (data.size > maxBytes) {
                    return Result.failure(IllegalArgumentException("Font file exceeds 8 MB limit."))
                }
                data
            } ?: return Result.failure(IllegalArgumentException("Unable to read selected file."))

            if (!hasValidFontHeader(bytes)) {
                return Result.failure(IllegalArgumentException("Selected file is not a valid TTF or OTF font."))
            }

            val displayName = resolveDisplayName(context, uri)
                .substringBeforeLast(".")
                .ifBlank { "Custom Font" }
                .take(32)

            val dir = File(context.filesDir, "custom_fonts").apply { mkdirs() }
            // Keep only the latest imported font to minimize disk and memory usage
            dir.listFiles()?.forEach { it.delete() }
            val ext = if (isOtf(bytes)) "otf" else "ttf"
            val target = File(dir, "user_font_${System.currentTimeMillis()}.$ext")
            FileOutputStream(target).use { it.write(bytes) }

            val tf = Typeface.createFromFile(target)
                ?: return Result.failure(IllegalArgumentException("Android could not load this font."))
            cachedPath = target.absolutePath
            cachedFamily = FontFamily(tf)

            Result.success(ImportedFont(target.absolutePath, displayName))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun resolveFontFamily(fontId: KeyboardFontId, customFontPath: String?): FontFamily {
        if (fontId == KeyboardFontId.CUSTOM && !customFontPath.isNullOrBlank()) {
            if (cachedPath == customFontPath && cachedFamily != null) {
                return cachedFamily!!
            }
            val file = File(customFontPath)
            if (file.exists() && file.canRead()) {
                return try {
                    val tf = Typeface.createFromFile(file)
                    val ff = FontFamily(tf)
                    cachedPath = customFontPath
                    cachedFamily = ff
                    ff
                } catch (_: Exception) {
                    resolveBuiltInFontFamily(KeyboardFontId.SYSTEM_SANS)
                }
            }
        }
        return resolveBuiltInFontFamily(fontId)
    }

    fun clearCache() {
        cachedPath = null
        cachedFamily = null
    }

    private fun hasValidFontHeader(bytes: ByteArray): Boolean {
        if (bytes.size < 12) return false
        val b0 = bytes[0].toInt() and 0xFF
        val b1 = bytes[1].toInt() and 0xFF
        val b2 = bytes[2].toInt() and 0xFF
        val b3 = bytes[3].toInt() and 0xFF
        val isTtf = (b0 == 0x00 && b1 == 0x01 && b2 == 0x00 && b3 == 0x00)
        val isTrue = (b0 == 0x74 && b1 == 0x72 && b2 == 0x75 && b3 == 0x65) // "true"
        val isOtf = isOtf(bytes)
        val isTtc = (b0 == 0x74 && b1 == 0x74 && b2 == 0x63 && b3 == 0x66) // "ttcf"
        return isTtf || isTrue || isOtf || isTtc
    }

    private fun isOtf(bytes: ByteArray): Boolean {
        return bytes.size >= 4 &&
            bytes[0] == 'O'.code.toByte() &&
            bytes[1] == 'T'.code.toByte() &&
            bytes[2] == 'T'.code.toByte() &&
            bytes[3] == 'O'.code.toByte()
    }

    private fun resolveDisplayName(context: Context, uri: Uri): String {
        return try {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst()) cursor.getString(0) else null
                } ?: "Custom Font"
        } catch (_: Exception) {
            "Custom Font"
        }
    }
}

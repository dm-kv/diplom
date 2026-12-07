package ru.netology.nework.data

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File

object MediaHelper {

    private const val MAX_IMAGE_SIZE = 2048
    private const val MAX_ATTACHMENT_BYTES = 15L * 1024 * 1024

    fun imageToPart(
        context: Context,
        uri: Uri,
        partName: String,
    ): MultipartBody.Part? {
        val type = context.contentResolver.getType(uri) ?: return null
        if (type != "image/jpeg" && type != "image/png") return null

        val size = querySize(context, uri)
        if (size > MAX_ATTACHMENT_BYTES) return null

        if (!fits(context, uri)) return null

        val file = copyToCache(context, uri) ?: return null
        val requestFile = file.asRequestBody(type.toMediaType())
        return MultipartBody.Part.createFormData(partName, file.name, requestFile)
    }

    fun attachmentToPart(
        context: Context,
        uri: Uri,
        partName: String,
    ): MultipartBody.Part? {
        val type = context.contentResolver.getType(uri) ?: return null
        if (querySize(context, uri) > MAX_ATTACHMENT_BYTES) return null

        val file = copyToCache(context, uri) ?: return null
        val requestFile = file.asRequestBody(type.toMediaType())
        return MultipartBody.Part.createFormData(partName, file.name, requestFile)
    }

    fun textPart(name: String, value: String): RequestBody =
        value.toRequestBody("text/plain".toMediaType())

    private fun querySize(context: Context, uri: Uri): Long {
        context.contentResolver.query(
            uri, arrayOf(OpenableColumns.SIZE), null, null, null
        )?.use { cursor ->
            val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
            if (sizeIndex >= 0 && cursor.moveToFirst()) {
                return cursor.getLong(sizeIndex)
            }
        }
        return 0L
    }

    private fun fits(context: Context, uri: Uri): Boolean {
        val options = android.graphics.BitmapFactory.Options().apply {
            inJustDecodeBounds = true
        }
        context.contentResolver.openInputStream(uri)?.use { stream ->
            android.graphics.BitmapFactory.decodeStream(stream, null, options)
        } ?: return false
        return options.outWidth in 1..MAX_IMAGE_SIZE &&
                options.outHeight in 1..MAX_IMAGE_SIZE
    }

    private fun copyToCache(context: Context, uri: Uri): File? {
        val file = File(context.cacheDir, "upload_${System.currentTimeMillis()}.tmp")
        return runCatching {
            context.contentResolver.openInputStream(uri)?.use { input ->
                file.outputStream().use { output -> input.copyTo(output) }
            } ?: return null
            file
        }.getOrNull()
    }
}
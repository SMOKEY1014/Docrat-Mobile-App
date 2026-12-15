package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.provider.OpenableColumns
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.util.concurrent.TimeUnit

class VwApiClient {
    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttp = OkHttpClient.Builder()
        .connectTimeout(25, TimeUnit.SECONDS)
        .readTimeout(45, TimeUnit.SECONDS)
        .writeTimeout(45, TimeUnit.SECONDS)
        .build()

    private val notifyAdapter = moshi.adapter(NotifyLeadRequest::class.java)
    private val licenceAdapter = moshi.adapter(LicenceDiscResult::class.java)
    private val careerDocAdapter = moshi.adapter(CareerDocRef::class.java)

    suspend fun notifyLead(payload: NotifyLeadRequest): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val json = notifyAdapter.toJson(payload)
            val request = Request.Builder()
                .url("${AppConfig.BASE_WEB_URL}/api/notify-lead")
                .post(json.toRequestBody("application/json; charset=utf-8".toMediaType()))
                .build()
            okHttp.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    throw IOException("Notification API failed with HTTP ${response.code}")
                }
            }
        }
    }

    suspend fun extractLicenceDisc(
        imageBytes: ByteArray,
        mimeType: String = "image/jpeg",
        fileName: String = "licence-disc.jpg"
    ): Result<LicenceDiscResult> = withContext(Dispatchers.IO) {
        runCatching {
            val request = Request.Builder()
                .url("${AppConfig.BASE_WEB_URL}/api/extract-licence-disc")
                .addHeader("X-File-Name", fileName)
                .post(imageBytes.toRequestBody(mimeType.toMediaType()))
                .build()
            okHttp.newCall(request).execute().use { response ->
                val bodyStr = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    throw IOException("Licence disc scan failed (${response.code}): $bodyStr")
                }
                licenceAdapter.fromJson(bodyStr)
                    ?: throw IOException("Could not parse licence disc scan response.")
            }
        }
    }

    suspend fun uploadCareerDoc(
        fileBytes: ByteArray,
        mimeType: String,
        fileName: String
    ): Result<CareerDocRef> = withContext(Dispatchers.IO) {
        runCatching {
            val request = Request.Builder()
                .url("${AppConfig.BASE_WEB_URL}/api/upload-career-doc")
                .addHeader("X-File-Name", fileName)
                .post(fileBytes.toRequestBody(mimeType.toMediaType()))
                .build()
            okHttp.newCall(request).execute().use { response ->
                val bodyStr = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    throw IOException("Document upload failed (${response.code}): $bodyStr")
                }
                careerDocAdapter.fromJson(bodyStr)
                    ?: throw IOException("Invalid response from document upload.")
            }
        }
    }

    suspend fun prepareCompressedLicenceImage(context: Context, uri: Uri): Result<Pair<ByteArray, String>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val resolver = context.contentResolver
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }

                val maxDim = 1600
                var sampleSize = 1
                while (bounds.outWidth / sampleSize > maxDim || bounds.outHeight / sampleSize > maxDim) {
                    sampleSize *= 2
                }

                val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
                val rawBitmap = resolver.openInputStream(uri)?.use {
                    BitmapFactory.decodeStream(it, null, decodeOpts)
                } ?: throw IOException("Could not read selected image.")

                val rotatedBitmap = applyExifRotation(context, uri, rawBitmap)

                val out = ByteArrayOutputStream()
                var quality = 85
                rotatedBitmap.compress(Bitmap.CompressFormat.JPEG, quality, out)
                while (out.size() > AppConfig.MAX_UPLOAD_BYTES && quality > 45) {
                    out.reset()
                    quality -= 15
                    rotatedBitmap.compress(Bitmap.CompressFormat.JPEG, quality, out)
                }

                if (rotatedBitmap !== rawBitmap) rawBitmap.recycle()
                rotatedBitmap.recycle()

                out.toByteArray() to "image/jpeg"
            }
        }

    suspend fun readCareerFileBytes(context: Context, uri: Uri): Result<Triple<ByteArray, String, String>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val resolver = context.contentResolver
                val mimeType = resolver.getType(uri) ?: "application/pdf"
                val supportedMime = when {
                    mimeType.contains("pdf", ignoreCase = true) -> "application/pdf"
                    mimeType.contains("png", ignoreCase = true) -> "image/png"
                    else -> "image/jpeg"
                }
                val fileName = queryFileName(context, uri)
                    ?: if (supportedMime == "application/pdf") "document.pdf" else "document.jpg"

                val bytes = resolver.openInputStream(uri)?.use { it.readBytes() }
                    ?: throw IOException("Could not open selected document.")
                if (bytes.size > AppConfig.MAX_UPLOAD_BYTES) {
                    throw IOException("File exceeds the 10 MB upload limit.")
                }
                Triple(bytes, supportedMime, fileName)
            }
        }

    private fun queryFileName(context: Context, uri: Uri): String? {
        return context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (nameIdx >= 0 && cursor.moveToFirst()) cursor.getString(nameIdx) else null
        }
    }

    private fun applyExifRotation(context: Context, uri: Uri, bitmap: Bitmap): Bitmap {
        val orientation = context.contentResolver.openInputStream(uri)?.use { stream ->
            ExifInterface(stream).getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL
            )
        } ?: ExifInterface.ORIENTATION_NORMAL

        val degrees = when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90f
            ExifInterface.ORIENTATION_ROTATE_180 -> 180f
            ExifInterface.ORIENTATION_ROTATE_270 -> 270f
            else -> 0f
        }
        if (degrees == 0f) return bitmap

        val matrix = Matrix().apply { postRotate(degrees) }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }
}

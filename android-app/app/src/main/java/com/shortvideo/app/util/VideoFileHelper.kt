package com.shortvideo.app.util

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import android.webkit.MimeTypeMap
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.util.Locale
import java.util.UUID

/** 发布视频前的本地文件准备：Uri 复制、拍摄 Uri 生成与临时文件清理。 */
object VideoFileHelper {
    private const val VIDEO_DIR = "videos"
    private const val CAMERA_DIR = "camera"

    suspend fun copyToInternal(context: Context, uriString: String): File = withContext(Dispatchers.IO) {
        val uri = runCatching { Uri.parse(uriString) }.getOrNull()
            ?: throw IOException("视频地址无效")

        if (uri.scheme == "file") {
            val file = uri.path?.let(::File)
            if (file != null && file.exists()) return@withContext file
            throw IOException("视频文件不存在")
        }

        val resolver = context.contentResolver
        val displayName = resolver.query(uri, null, null, null, null)?.use { cursor ->
            val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (index >= 0 && cursor.moveToFirst()) cursor.getString(index) else null
        }

        val mimeType = resolver.getType(uri)
        val rawExtension = displayName
            ?.substringAfterLast('.', missingDelimiterValue = "")
            ?.takeIf { it.isNotBlank() }
            ?: MimeTypeMap.getSingleton().getExtensionFromMimeType(mimeType)
            ?: "mp4"

        val extension = rawExtension.lowercase(Locale.US)
            .replace(Regex("[^a-z0-9]"), "")
            .ifBlank { "mp4" }

        val directory = File(context.filesDir, VIDEO_DIR).apply { mkdirs() }
        val target = File(directory, "video_${UUID.randomUUID()}.$extension")

        val input = resolver.openInputStream(uri) ?: throw IOException("无法读取视频")
        input.use { source ->
            FileOutputStream(target).use { output ->
                source.copyTo(output)
            }
        }

        if (target.length() <= 0L) {
            target.delete()
            throw IOException("视频文件为空")
        }
        target
    }

    fun createCameraUri(context: Context): Uri {
        val directory = File(context.cacheDir, CAMERA_DIR).apply { mkdirs() }
        val file = File(directory, "VIDEO_${System.currentTimeMillis()}.mp4")
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }

    fun deleteQuietly(path: String?) {
        if (path.isNullOrBlank()) return
        runCatching {
            val file = File(path)
            if (file.exists() && (file.name.startsWith("video_") || file.name.startsWith("VIDEO_"))) {
                file.delete()
            }
        }
    }
}

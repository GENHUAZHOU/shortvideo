package com.shortvideo.app.util

import android.content.Context
import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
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

/** 发布视频前的本地文件准备：Uri 复制、FFmpeg 压缩、拍摄 Uri 生成与临时文件清理。 */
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

    /**
     * 使用 FFmpeg 原生内核进行视频转码与压制（减少文件体积，加快发布上传）
     */
    suspend fun compressVideoWithFFmpeg(
        inputFile: File,
        onProgress: (Int) -> Unit = {},
    ): File = withContext(Dispatchers.IO) {
        val parent = inputFile.parentFile ?: return@withContext inputFile
        val compressedFile = File(parent, "compressed_${inputFile.name}")
        val result = FFmpegHelper.compressVideo(
            inputPath = inputFile.absolutePath,
            outputPath = compressedFile.absolutePath,
            crf = 26,
            onProgress = onProgress,
        )
        if (result.isSuccess && compressedFile.exists() && compressedFile.length() > 0) {
            inputFile.delete()
            compressedFile
        } else {
            inputFile
        }
    }

    /** 提取视频首帧作为封面缩略图，超宽时等比缩放以控制内存。 */
    suspend fun extractThumbnail(path: String, maxWidth: Int = 720): Bitmap? =
        withContext(Dispatchers.IO) {
            if (path.isBlank()) return@withContext null
            runCatching {
                val retriever = MediaMetadataRetriever()
                try {
                    retriever.setDataSource(path)
                    val raw = retriever.getFrameAtTime(
                        0,
                        MediaMetadataRetriever.OPTION_CLOSEST_SYNC,
                    ) ?: return@runCatching null
                    if (raw.width <= maxWidth) {
                        raw
                    } else {
                        val targetHeight = (raw.height * maxWidth.toFloat() / raw.width).toInt()
                        Bitmap.createScaledBitmap(raw, maxWidth, targetHeight, true)
                    }
                } finally {
                    retriever.release()
                }
            }.getOrNull()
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
            if (file.exists() && (file.name.startsWith("video_") || file.name.startsWith("VIDEO_") || file.name.startsWith("compressed_"))) {
                file.delete()
            }
        }
    }
}

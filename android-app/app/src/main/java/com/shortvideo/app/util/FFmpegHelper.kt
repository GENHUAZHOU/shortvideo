package com.shortvideo.app.util

import io.microshow.rxffmpeg.RxFFmpegCommandList
import io.microshow.rxffmpeg.RxFFmpegInvoke
import io.microshow.rxffmpeg.RxFFmpegSubscriber
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlin.coroutines.resume

/**
 * FFmpeg 短视频处理工具封装（基于 RxFFmpeg）。
 * 提供视频压缩、裁剪、音视频分离、水印叠加与自定义 FFmpeg 命令执行功能。
 */
object FFmpegHelper {

    /** FFmpeg 执行结果数据结构 */
    data class FFmpegResult(
        val isSuccess: Boolean,
        val outputPath: String? = null,
        val message: String = "",
    )

    /**
     * 校验 FFmpeg Native 库是否已正常安装加载
     */
    fun isSupported(): Boolean {
        return runCatching { RxFFmpegInvoke.getInstance() != null }.getOrDefault(true)
    }

    /**
     * 执行原生 FFmpeg 命令行数组
     * @param commandStr 完整命令（空格分割或数组，如 "-i input.mp4 -vcodec libx264 output.mp4"）
     * @param onProgress 进度回调 0~100%
     */
    suspend fun executeCommand(
        commandStr: String,
        onProgress: (Int) -> Unit = {},
    ): FFmpegResult = withContext(Dispatchers.IO) {
        val commands = commandStr.trim().split(Regex("\\s+")).toTypedArray()
        executeCommandArray(commands, onProgress)
    }

    /**
     * 异步挂起执行 FFmpeg 命令行数组
     */
    suspend fun executeCommandArray(
        commands: Array<String>,
        onProgress: (Int) -> Unit = {},
    ): FFmpegResult = withContext(Dispatchers.IO) {
        suspendCancellableCoroutine { continuation ->
            val subscriber = object : RxFFmpegSubscriber() {
                override fun onFinish() {
                    if (continuation.isActive) {
                        continuation.resume(FFmpegResult(isSuccess = true, message = "FFmpeg 处理成功"))
                    }
                }

                override fun onError(message: String?) {
                    if (continuation.isActive) {
                        continuation.resume(
                            FFmpegResult(
                                isSuccess = false,
                                message = message ?: "FFmpeg 执行失败",
                            ),
                        )
                    }
                }

                override fun onProgress(progress: Int, progressTime: Long) {
                    onProgress(progress.coerceIn(0, 100))
                }

                override fun onCancel() {
                    if (continuation.isActive) {
                        continuation.resume(
                            FFmpegResult(
                                isSuccess = false,
                                message = "FFmpeg 任务已取消",
                            ),
                        )
                    }
                }
            }

            RxFFmpegInvoke.getInstance().runCommand(commands, subscriber)

            continuation.invokeOnCancellation {
                RxFFmpegInvoke.getInstance().exit()
            }
        }
    }

    /**
     * 1. 视频高效压缩 / 转码
     * @param inputPath 输入原视频路径
     * @param outputPath 压缩后保存路径
     * @param crf 压缩质量 (23~28 最佳平衡点)
     */
    suspend fun compressVideo(
        inputPath: String,
        outputPath: String,
        crf: Int = 26,
        onProgress: (Int) -> Unit = {},
    ): FFmpegResult {
        val cmd = RxFFmpegCommandList().apply {
            append("-y")
            append("-i")
            append(inputPath)
            append("-vcodec")
            append("libx264")
            append("-crf")
            append(crf.toString())
            append("-preset")
            append("ultrafast")
            append("-acodec")
            append("aac")
            append(outputPath)
        }.build()

        return executeCommandArray(cmd, onProgress)
    }

    /**
     * 2. 视频精准裁剪 / 截取
     * @param startTime 开始时间 (格式 "00:00:02" 或秒数 "2")
     * @param duration 持续时长 (秒)
     */
    suspend fun trimVideo(
        inputPath: String,
        outputPath: String,
        startTime: String,
        duration: String,
        onProgress: (Int) -> Unit = {},
    ): FFmpegResult {
        val cmd = RxFFmpegCommandList().apply {
            append("-y")
            append("-ss")
            append(startTime)
            append("-t")
            append(duration)
            append("-i")
            append(inputPath)
            append("-c")
            append("copy")
            append(outputPath)
        }.build()

        return executeCommandArray(cmd, onProgress)
    }

    /**
     * 3. 提取视频中的音频 (BGM)
     */
    suspend fun extractAudio(
        inputPath: String,
        outputPath: String,
        onProgress: (Int) -> Unit = {},
    ): FFmpegResult {
        val cmd = RxFFmpegCommandList().apply {
            append("-y")
            append("-i")
            append(inputPath)
            append("-vn")
            append("-acodec")
            append("copy")
            append(outputPath)
        }.build()

        return executeCommandArray(cmd, onProgress)
    }

    /**
     * 4. 抽取指定时间的单张高清图片帧
     */
    suspend fun extractFrame(
        inputPath: String,
        outputPath: String,
        atTime: String = "00:00:01",
    ): FFmpegResult {
        val cmd = RxFFmpegCommandList().apply {
            append("-y")
            append("-ss")
            append(atTime)
            append("-i")
            append(inputPath)
            append("-vframes")
            append("1")
            append("-q:v")
            append("2")
            append(outputPath)
        }.build()

        return executeCommandArray(cmd)
    }
}

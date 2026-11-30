package tech.hading.shortvideo.admin.infra.transcode;

import tech.hading.shortvideo.admin.common.BusinessException;
import tech.hading.shortvideo.admin.common.ErrorCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * FFmpeg 转码服务封装（骨架实现）。
 * <p>
 * 实际生产建议把转码下沉为独立 worker 消费 MQ 任务；此处保留同步/异步两套调用，
 * 演示 ffmpeg 命令编排、HLS 切片与进度回调的接入点。
 * </p>
 */
@Slf4j
@Service
public class TranscodeService {

    @Value("${transcode.ffmpeg-path:ffmpeg}")
    private String ffmpegPath;

    @Value("${transcode.work-dir:/tmp/shortvideo-transcode}")
    private String workDir;

    /** 同步执行转码命令（用于小规模/调试场景）。 */
    public void transcode(String inputPath, String outputPath) {
        List<String> command = buildCommand(inputPath, outputPath);
        execute(command);
    }

    /** 异步转码，返回 CompletableFuture 供上层监控任务状态。 */
    @Async
    public CompletableFuture<Boolean> transcodeAsync(Long videoId, String inputPath, String outputPath) {
        try {
            transcode(inputPath, outputPath);
            log.info("视频转码完成: videoId={}", videoId);
            return CompletableFuture.completedFuture(true);
        } catch (Exception e) {
            log.error("视频转码失败: videoId={}", videoId, e);
            return CompletableFuture.completedFuture(false);
        }
    }

    /** HLS 切片命令编排：生成 m3u8 + ts，便于 Nginx Range/自适应播放。 */
    public void transcodeToHls(String inputPath, String outputDir) {
        new File(outputDir).mkdirs();
        List<String> command = List.of(
                ffmpegPath, "-y", "-i", inputPath,
                "-c:v", "libx264", "-c:a", "aac",
                "-hls_time", "10", "-hls_list_size", "0",
                "-f", "hls", outputDir + "/index.m3u8"
        );
        execute(command);
    }

    private List<String> buildCommand(String inputPath, String outputPath) {
        List<String> command = new ArrayList<>();
        command.add(ffmpegPath);
        command.add("-y");
        command.add("-i");
        command.add(inputPath);
        command.add("-c:v");
        command.add("libx264");
        command.add("-preset");
        command.add("veryfast");
        command.add("-crf");
        command.add("23");
        command.add("-movflags");
        command.add("+faststart");
        command.add("-c:a");
        command.add("aac");
        command.add("-b:a");
        command.add("128k");
        command.add(outputPath);
        return command;
    }

    private void execute(List<String> command) {
        ProcessBuilder builder = new ProcessBuilder(command);
        builder.directory(new File(workDir));
        builder.redirectErrorStream(true);
        try {
            Process process = builder.start();
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    log.debug("[ffmpeg] {}", line);
                }
            }
            int exitCode = process.waitFor();
            if (exitCode != 0) {
                throw BusinessException.of(ErrorCode.TRANSCODE_FAILED, "FFmpeg 退出码=" + exitCode);
            }
        } catch (java.io.IOException e) {
            log.error("启动 FFmpeg 失败", e);
            throw BusinessException.of(ErrorCode.TRANSCODE_FAILED);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw BusinessException.of(ErrorCode.TRANSCODE_FAILED, "转码被中断");
        }
    }
}

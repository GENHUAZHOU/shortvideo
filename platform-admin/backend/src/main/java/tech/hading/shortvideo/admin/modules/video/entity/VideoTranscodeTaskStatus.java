package tech.hading.shortvideo.admin.modules.video.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;

/** 转码任务状态，对应 video_transcode_tasks.status。 */
@Getter
@AllArgsConstructor
public enum VideoTranscodeTaskStatus {

    QUEUED(0, "排队"),
    PROCESSING(1, "处理中"),
    SUCCESS(2, "成功"),
    FAILED(3, "失败");

    private final int code;
    private final String description;

    public static VideoTranscodeTaskStatus of(int code) {
        for (VideoTranscodeTaskStatus status : values()) {
            if (status.code == code) {
                return status;
            }
        }
        return QUEUED;
    }
}

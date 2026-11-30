package tech.hading.shortvideo.admin.modules.video.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;

/** 视频生命周期状态。 */
@Getter
@AllArgsConstructor
public enum VideoStatus {

    DRAFT(0, "草稿"),
    TRANSCODING(1, "转码中"),
    PENDING_REVIEW(2, "待审核"),
    PUBLISHED(3, "已发布"),
    REJECTED(4, "审核驳回"),
    OFFLINE(5, "已下架");

    private final int code;
    private final String description;

    public static VideoStatus of(int code) {
        for (VideoStatus status : values()) {
            if (status.code == code) {
                return status;
            }
        }
        return DRAFT;
    }
}

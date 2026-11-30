package tech.hading.shortvideo.admin.modules.notification.entity;

import lombok.Data;

import java.time.LocalDateTime;

/** 消息通知实体。 */
@Data
public class Notification {
    private Long id;
    private Long userId;
    /** SYSTEM / AUDIT / LIKE / COMMENT / FOLLOW。 */
    private String type;
    private String title;
    private String content;
    private Integer isRead;
    private Long relatedId;
    private LocalDateTime createdAt;
}

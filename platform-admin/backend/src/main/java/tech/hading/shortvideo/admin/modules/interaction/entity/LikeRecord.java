package tech.hading.shortvideo.admin.modules.interaction.entity;

import lombok.Data;

import java.time.LocalDateTime;

/** 点赞记录。 */
@Data
public class LikeRecord {
    private Long id;
    private Long userId;
    private Long videoId;
    private LocalDateTime createdAt;
}

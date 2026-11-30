package tech.hading.shortvideo.admin.modules.interaction.entity;

import lombok.Data;

import java.time.LocalDateTime;

/** 收藏记录。 */
@Data
public class FavoriteRecord {
    private Long id;
    private Long userId;
    private Long videoId;
    private LocalDateTime createdAt;
}

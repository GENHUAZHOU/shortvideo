package tech.hading.shortvideo.admin.modules.interaction.entity;

import lombok.Data;

import java.time.LocalDateTime;

/** 关注记录：follower 关注 followee。 */
@Data
public class FollowRecord {
    private Long id;
    private Long followerId;
    private Long followeeId;
    private LocalDateTime createdAt;
}

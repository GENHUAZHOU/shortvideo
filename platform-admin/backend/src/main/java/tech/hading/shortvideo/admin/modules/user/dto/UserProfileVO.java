package tech.hading.shortvideo.admin.modules.user.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/** 用户中心个人资料与互动统计。 */
@Data
public class UserProfileVO {

    private Long id;
    private String username;
    private String nickname;
    private String avatar;
    private String phone;
    private String email;
    private LocalDateTime createdAt;

    private long followingCount;
    private long followerCount;
    private long likeCount;
    private long historyCount;
    private long favoriteCount;

    /** 最近关注的若干账号，供个人中心快捷展示。 */
    private List<FollowItem> recentFollowing;

    @Data
    public static class FollowItem {
        private Long id;
        private String nickname;
        private String avatar;
        private LocalDateTime followedAt;
    }
}

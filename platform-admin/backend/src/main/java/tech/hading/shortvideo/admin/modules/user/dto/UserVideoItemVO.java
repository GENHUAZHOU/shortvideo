package tech.hading.shortvideo.admin.modules.user.dto;

import lombok.Data;

import java.time.LocalDateTime;

/** 用户中心视频列表项（历史播放、点赞）。 */
@Data
public class UserVideoItemVO {

    private Long id;
    private String title;
    private String description;
    private String coverUrl;
    private String playUrl;
    private String creatorName;
    private Long creatorId;
    private Long viewCount;
    private Long likeCount;
    private Long commentCount;
    private LocalDateTime actionAt;
}

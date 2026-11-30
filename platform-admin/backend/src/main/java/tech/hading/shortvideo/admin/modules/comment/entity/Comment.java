package tech.hading.shortvideo.admin.modules.comment.entity;

import lombok.Data;

import java.time.LocalDateTime;

/** 评论实体（含展示用的用户信息冗余字段）。 */
@Data
public class Comment {

    private Long id;
    private Long videoId;
    private Long userId;
    private Long parentId;
    private String content;
    private Integer likeCount;
    /** 1-正常 0-隐藏。 */
    private Integer status;
    private LocalDateTime createdAt;

    /** 以下字段由关联查询填充，非表字段。 */
    private String nickname;
    private String avatar;
    private String videoTitle;
}

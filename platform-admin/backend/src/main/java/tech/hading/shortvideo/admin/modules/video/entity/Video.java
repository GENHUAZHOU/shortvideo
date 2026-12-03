package tech.hading.shortvideo.admin.modules.video.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/** 视频主表实体。 */
@Data
@TableName("videos")
public class Video {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 创作者用户 id。 */
    @TableField("creator_id")
    private Long creatorId;

    private String title;
    private String description;

    @TableField("category_id")
    private Long categoryId;

    @TableField("cover_url")
    private String coverUrl;

    /** MinIO 中的原始对象名。 */
    @TableField("object_name")
    private String objectName;

    /** 转码后播放地址（或 HLS m3u8 地址）。 */
    @TableField("play_url")
    private String playUrl;

    /** 时长（秒）。 */
    private Integer duration;
    private Integer width;
    private Integer height;

    /** 文件大小（字节）。 */
    private Long size;

    /** 见 VideoStatus。 */
    private Integer status;

    /** 转码进度 0-100。 */
    @TableField("transcode_progress")
    private Integer transcodeProgress;

    @TableField("view_count")
    private Long viewCount;

    @TableField("like_count")
    private Long likeCount;

    @TableField("favorite_count")
    private Long favoriteCount;

    @TableField("comment_count")
    private Long commentCount;

    @TableField("share_count")
    private Long shareCount;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    /** 推荐流展示用：创作者昵称（非表字段）。 */
    @TableField(exist = false)
    private String creatorName;

    /** 推荐流展示用：创作者头像（非表字段）。 */
    @TableField(exist = false)
    private String creatorAvatar;
}

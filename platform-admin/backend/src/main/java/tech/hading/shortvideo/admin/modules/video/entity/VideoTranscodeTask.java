package tech.hading.shortvideo.admin.modules.video.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/** 视频转码任务记录。 */
@Data
@TableName("video_transcode_tasks")
public class VideoTranscodeTask {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField(value = "video_id")
    private Long videoId;

    /** 源对象名 / 输出对象名。 */
    @TableField(value = "source_object")
    private String sourceObject;

    @TableField(value = "output_object")
    private String outputObject;

    /** 见 VideoTranscodeTaskStatus，2 表示已完成。 */
    private Integer status;

    private Integer progress;

    @TableField(value = "error_message")
    private String errorMessage;

    @TableField(value = "created_at")
    private LocalDateTime createdAt;

    @TableField(value = "updated_at")
    private LocalDateTime updatedAt;
}

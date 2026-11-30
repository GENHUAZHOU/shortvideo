package tech.hading.shortvideo.admin.modules.audit.entity;

import lombok.Data;

import java.time.LocalDateTime;

/** 内容审核记录。 */
@Data
public class Audit {
    private Long id;
    /** 审核对象类型：VIDEO / COMMENT。 */
    private String targetType;
    private Long targetId;
    private Long auditorId;
    /** 1-通过 0-驳回。 */
    private Integer status;
    private String reason;
    private LocalDateTime createdAt;

    /** 联表展示字段。 */
    private String targetTitle;
    private String auditorName;
}

package tech.hading.shortvideo.admin.modules.system.entity;

import lombok.Data;

import java.time.LocalDateTime;

/** 系统配置实体（KV 形式）。 */
@Data
public class SystemConfig {
    private Long id;
    private String configKey;
    private String configValue;
    private String remark;
    private LocalDateTime updatedAt;
}

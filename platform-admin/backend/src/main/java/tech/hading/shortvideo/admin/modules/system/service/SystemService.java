package tech.hading.shortvideo.admin.modules.system.service;

import tech.hading.shortvideo.admin.modules.system.entity.SystemConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;

import java.util.List;

/** 系统配置服务：KV 配置的读取、保存与删除。 */
@Service
@RequiredArgsConstructor
public class SystemService {

    private static final RowMapper<SystemConfig> ROW_MAPPER = (rs, rowNum) -> {
        SystemConfig c = new SystemConfig();
        c.setId(rs.getLong("id"));
        c.setConfigKey(rs.getString("config_key"));
        c.setConfigValue(rs.getString("config_value"));
        c.setRemark(rs.getString("remark"));
        c.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        return c;
    };

    private final JdbcTemplate jdbcTemplate;

    public List<SystemConfig> list() {
        return jdbcTemplate.query("SELECT * FROM system_configs ORDER BY config_key", ROW_MAPPER);
    }

    public String get(String key, String defaultValue) {
        List<String> values = jdbcTemplate.queryForList(
                "SELECT config_value FROM system_configs WHERE config_key = ?", String.class, key);
        return values.isEmpty() ? defaultValue : values.get(0);
    }

    /** 幂等写入：存在则更新，不存在则插入。 */
    public void save(String key, String value, String remark) {
        jdbcTemplate.update(
                "INSERT INTO system_configs (config_key, config_value, remark) VALUES (?, ?, ?) " +
                        "ON CONFLICT (config_key) DO UPDATE SET config_value = EXCLUDED.config_value, " +
                        "remark = EXCLUDED.remark, updated_at = NOW()", key, value, remark);
    }

    public void delete(String key) {
        jdbcTemplate.update("DELETE FROM system_configs WHERE config_key = ?", key);
    }
}

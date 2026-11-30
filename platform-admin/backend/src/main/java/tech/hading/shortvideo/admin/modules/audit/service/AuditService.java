package tech.hading.shortvideo.admin.modules.audit.service;

import tech.hading.shortvideo.admin.modules.audit.entity.Audit;
import tech.hading.shortvideo.admin.modules.video.service.VideoService;
import tech.hading.shortvideo.admin.security.SecurityUser;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

/** 内容审核服务：待审队列、审核通过/驳回、审核历史。 */
@Service
@RequiredArgsConstructor
public class AuditService {

    private static final RowMapper<Audit> ROW_MAPPER = (rs, rowNum) -> {
        Audit a = new Audit();
        a.setId(rs.getLong("id"));
        a.setTargetType(rs.getString("target_type"));
        a.setTargetId(rs.getLong("target_id"));
        long auditorId = rs.getLong("auditor_id");
        a.setAuditorId(rs.wasNull() ? null : auditorId);
        a.setStatus(rs.getInt("status"));
        a.setReason(rs.getString("reason"));
        a.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        String name = rs.getString("auditor_name");
        if (name != null) {
            a.setAuditorName(name);
        }
        return a;
    };

    private final JdbcTemplate jdbcTemplate;
    private final VideoService videoService;

    /** 待审核视频队列（videos.status = 2）。 */
    public List<Map<String, Object>> pendingVideos(int limit, int offset) {
        return jdbcTemplate.queryForList(
                "SELECT v.id, v.title, v.description, v.cover_url, v.play_url, v.created_at, " +
                        "u.nickname AS creator_name, c.name AS category_name " +
                        "FROM videos v LEFT JOIN users u ON u.id = v.creator_id " +
                        "LEFT JOIN categories c ON c.id = v.category_id " +
                        "WHERE v.status = 2 ORDER BY v.created_at ASC LIMIT ? OFFSET ?", limit, offset);
    }

    /** 提交审核结果：记录 audit 表并更新视频状态。 */
    @Transactional
    public void review(Long videoId, boolean passed, String reason, SecurityUser auditor) {
        jdbcTemplate.update(
                "INSERT INTO audits (target_type, target_id, auditor_id, status, reason) VALUES ('VIDEO', ?, ?, ?, ?)",
                videoId, auditor.getUserId(), passed ? 1 : 0, reason);
        videoService.applyAuditResult(videoId, passed);
    }

    /** 审核历史。 */
    public List<Audit> history(int limit, int offset) {
        return jdbcTemplate.query(
                "SELECT a.*, u.nickname AS auditor_name FROM audits a " +
                        "LEFT JOIN users u ON u.id = a.auditor_id " +
                        "ORDER BY a.created_at DESC LIMIT ? OFFSET ?", ROW_MAPPER, limit, offset);
    }

    /** 统计今日待审数量，供看板红点展示。 */
    public long pendingCount() {
        Long count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM videos WHERE status = 2", Long.class);
        return count == null ? 0L : count;
    }
}

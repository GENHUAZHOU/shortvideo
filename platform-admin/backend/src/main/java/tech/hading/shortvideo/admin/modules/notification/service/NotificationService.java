package tech.hading.shortvideo.admin.modules.notification.service;

import tech.hading.shortvideo.admin.modules.notification.entity.Notification;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;

import java.util.List;

/** 消息通知服务：站内消息列表、标记已读、批量推送。 */
@Service
@RequiredArgsConstructor
public class NotificationService {

    private static final RowMapper<Notification> ROW_MAPPER = (rs, rowNum) -> {
        Notification n = new Notification();
        n.setId(rs.getLong("id"));
        n.setUserId(rs.getLong("user_id"));
        n.setType(rs.getString("type"));
        n.setTitle(rs.getString("title"));
        n.setContent(rs.getString("content"));
        n.setIsRead(rs.getInt("is_read"));
        long relatedId = rs.getLong("related_id");
        n.setRelatedId(rs.wasNull() ? null : relatedId);
        n.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        return n;
    };

    private final JdbcTemplate jdbcTemplate;

    public List<Notification> list(Long userId, int limit, int offset) {
        return jdbcTemplate.query(
                "SELECT * FROM notifications WHERE user_id = ? ORDER BY created_at DESC LIMIT ? OFFSET ?",
                ROW_MAPPER, userId, limit, offset);
    }

    public long unreadCount(Long userId) {
        Long count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM notifications WHERE user_id = ? AND is_read = 0", Long.class, userId);
        return count == null ? 0L : count;
    }

    public void markRead(Long id, Long userId) {
        jdbcTemplate.update("UPDATE notifications SET is_read = 1 WHERE id = ? AND user_id = ?", id, userId);
    }

    public void markAllRead(Long userId) {
        jdbcTemplate.update("UPDATE notifications SET is_read = 1 WHERE user_id = ? AND is_read = 0", userId);
    }

    /** 系统广播：给所有用户插入一条通知。 */
    public void broadcast(String title, String content) {
        jdbcTemplate.update(
                "INSERT INTO notifications (user_id, type, title, content, is_read) " +
                        "SELECT id, 'SYSTEM', ?, ?, 0 FROM users WHERE status = 1", title, content);
    }

    /** 定向发送（审核结果、互动提醒等）。 */
    public void send(Long userId, String type, String title, String content, Long relatedId) {
        jdbcTemplate.update(
                "INSERT INTO notifications (user_id, type, title, content, is_read, related_id) " +
                        "VALUES (?, ?, ?, ?, 0, ?)", userId, type, title, content, relatedId);
    }
}

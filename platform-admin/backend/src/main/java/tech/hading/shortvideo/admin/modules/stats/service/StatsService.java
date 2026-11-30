package tech.hading.shortvideo.admin.modules.stats.service;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/** 数据统计服务：基于 SQL 聚合的平台看板与创作者看板。 */
@Service
@RequiredArgsConstructor
public class StatsService {

    private final JdbcTemplate jdbcTemplate;

    /** 平台总览指标。 */
    public Map<String, Object> adminOverview() {
        return jdbcTemplate.queryForMap(
                "SELECT " +
                        "(SELECT COUNT(*) FROM users) AS user_count, " +
                        "(SELECT COUNT(*) FROM videos) AS video_count, " +
                        "(SELECT COUNT(*) FROM videos WHERE status = 3) AS published_count, " +
                        "(SELECT COUNT(*) FROM videos WHERE status = 2) AS pending_count, " +
                        "(SELECT COALESCE(SUM(view_count), 0) FROM videos) AS total_views, " +
                        "(SELECT COUNT(*) FROM users WHERE created_at >= CURRENT_DATE) AS today_users, " +
                        "(SELECT COUNT(*) FROM videos WHERE created_at >= CURRENT_DATE) AS today_videos");
    }

    /** 创作者个人中心指标。 */
    public Map<String, Object> creatorOverview(Long userId) {
        return jdbcTemplate.queryForMap(
                "SELECT " +
                        "(SELECT COUNT(*) FROM videos WHERE creator_id = ?) AS video_count, " +
                        "(SELECT COALESCE(SUM(view_count), 0) FROM videos WHERE creator_id = ?) AS total_views, " +
                        "(SELECT COALESCE(SUM(like_count), 0) FROM videos WHERE creator_id = ?) AS total_likes, " +
                        "(SELECT COALESCE(SUM(favorite_count), 0) FROM videos WHERE creator_id = ?) AS total_favorites, " +
                        "(SELECT COALESCE(SUM(comment_count), 0) FROM videos WHERE creator_id = ?) AS total_comments, " +
                        "(SELECT COUNT(*) FROM follows WHERE followee_id = ?) AS follower_count",
                userId, userId, userId, userId, userId, userId);
    }

    /** 近 N 天发布趋势（按天聚合，缺失日期补 0）。 */
    public List<Map<String, Object>> publishTrend(int days, Long creatorId) {
        String sql = "WITH days AS (SELECT generate_series(CURRENT_DATE - ?, CURRENT_DATE, '1 day')::date AS day) " +
                "SELECT d.day::text AS date, COUNT(v.id) AS count FROM days d " +
                "LEFT JOIN videos v ON v.created_at >= d.day AND v.created_at < d.day + 1 " +
                (creatorId == null ? "" : "AND v.creator_id = ? ") +
                "GROUP BY d.day ORDER BY d.day";
        if (creatorId == null) {
            return jdbcTemplate.queryForList(sql, days);
        }
        return jdbcTemplate.queryForList(sql, days, creatorId);
    }

    /** 播放量 Top10 视频。 */
    public List<Map<String, Object>> topVideos(int limit) {
        return jdbcTemplate.queryForList(
                "SELECT v.id, v.title, v.view_count, v.like_count, u.nickname AS creator " +
                        "FROM videos v LEFT JOIN users u ON u.id = v.creator_id " +
                        "WHERE v.status = 3 ORDER BY v.view_count DESC LIMIT ?", limit);
    }

    /** 分类占比分布。 */
    public List<Map<String, Object>> categoryDistribution() {
        return jdbcTemplate.queryForList(
                "SELECT COALESCE(c.name, '未分类') AS name, COUNT(*) AS value " +
                        "FROM videos v LEFT JOIN categories c ON c.id = v.category_id " +
                        "WHERE v.status = 3 GROUP BY c.name ORDER BY value DESC");
    }
}

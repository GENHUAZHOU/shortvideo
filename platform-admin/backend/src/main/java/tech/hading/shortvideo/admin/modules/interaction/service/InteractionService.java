package tech.hading.shortvideo.admin.modules.interaction.service;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

/** 互动服务：点赞、收藏、关注（全部为幂等 toggle 操作）。 */
@Service
@RequiredArgsConstructor
public class InteractionService {

    private final JdbcTemplate jdbcTemplate;

    /** 点赞/取消点赞，返回操作后是否已点赞。 */
    @Transactional
    public boolean toggleLike(Long videoId, Long userId) {
        Integer exists = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM likes WHERE user_id = ? AND video_id = ?", Integer.class, userId, videoId);
        boolean liked = exists == null || exists == 0;
        if (liked) {
            jdbcTemplate.update("INSERT INTO likes (user_id, video_id) VALUES (?, ?) " +
                    "ON CONFLICT (user_id, video_id) DO NOTHING", userId, videoId);
            jdbcTemplate.update("UPDATE videos SET like_count = like_count + 1 WHERE id = ?", videoId);
        } else {
            jdbcTemplate.update("DELETE FROM likes WHERE user_id = ? AND video_id = ?", userId, videoId);
            jdbcTemplate.update("UPDATE videos SET like_count = GREATEST(like_count - 1, 0) WHERE id = ?", videoId);
        }
        return liked;
    }

    /** 收藏/取消收藏。 */
    @Transactional
    public boolean toggleFavorite(Long videoId, Long userId) {
        Integer exists = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM favorites WHERE user_id = ? AND video_id = ?", Integer.class, userId, videoId);
        boolean favorited = exists == null || exists == 0;
        if (favorited) {
            jdbcTemplate.update("INSERT INTO favorites (user_id, video_id) VALUES (?, ?) " +
                    "ON CONFLICT (user_id, video_id) DO NOTHING", userId, videoId);
            jdbcTemplate.update("UPDATE videos SET favorite_count = favorite_count + 1 WHERE id = ?", videoId);
        } else {
            jdbcTemplate.update("DELETE FROM favorites WHERE user_id = ? AND video_id = ?", userId, videoId);
            jdbcTemplate.update("UPDATE videos SET favorite_count = GREATEST(favorite_count - 1, 0) WHERE id = ?", videoId);
        }
        return favorited;
    }

    /** 关注/取消关注，不能关注自己。 */
    @Transactional
    public boolean toggleFollow(Long targetUserId, Long followerId) {
        if (targetUserId.equals(followerId)) {
            return false;
        }
        Integer exists = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM follows WHERE follower_id = ? AND followee_id = ?",
                Integer.class, followerId, targetUserId);
        boolean followed = exists == null || exists == 0;
        if (followed) {
            jdbcTemplate.update("INSERT INTO follows (follower_id, followee_id) VALUES (?, ?) " +
                    "ON CONFLICT (follower_id, followee_id) DO NOTHING", followerId, targetUserId);
        } else {
            jdbcTemplate.update("DELETE FROM follows WHERE follower_id = ? AND followee_id = ?",
                    followerId, targetUserId);
        }
        return followed;
    }

    /** 视频互动计数。 */
    public Map<String, Object> counts(Long videoId) {
        return jdbcTemplate.queryForMap(
                "SELECT like_count, favorite_count, comment_count, share_count, view_count FROM videos WHERE id = ?",
                videoId);
    }

    /** 当前用户对视频的互动状态。 */
    public Map<String, Object> status(Long videoId, Long userId) {
        return jdbcTemplate.queryForMap(
                "SELECT (SELECT COUNT(*) FROM likes WHERE user_id = ? AND video_id = ?) AS liked, " +
                        "(SELECT COUNT(*) FROM favorites WHERE user_id = ? AND video_id = ?) AS favorited, " +
                        "(SELECT COUNT(*) FROM follows f JOIN videos v ON v.creator_id = f.followee_id " +
                        " WHERE f.follower_id = ? AND v.id = ?) AS followed",
                userId, videoId, userId, videoId, userId, videoId);
    }

    public List<Map<String, Object>> followers(Long userId) {
        return jdbcTemplate.queryForList(
                "SELECT u.id, u.nickname, u.avatar FROM follows f JOIN users u ON u.id = f.follower_id " +
                        "WHERE f.followee_id = ? ORDER BY f.created_at DESC", userId);
    }

    public List<Map<String, Object>> following(Long userId) {
        return jdbcTemplate.queryForList(
                "SELECT u.id, u.nickname, u.avatar FROM follows f JOIN users u ON u.id = f.followee_id " +
                        "WHERE f.follower_id = ? ORDER BY f.created_at DESC", userId);
    }
}

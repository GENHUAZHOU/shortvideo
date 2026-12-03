package tech.hading.shortvideo.admin.modules.user.service;

import tech.hading.shortvideo.admin.common.BusinessException;
import tech.hading.shortvideo.admin.common.ErrorCode;
import tech.hading.shortvideo.admin.modules.user.dto.PasswordChangeRequest;
import tech.hading.shortvideo.admin.modules.user.dto.ProfileUpdateRequest;
import tech.hading.shortvideo.admin.modules.user.dto.UserProfileVO;
import tech.hading.shortvideo.admin.modules.user.dto.UserVideoItemVO;
import tech.hading.shortvideo.admin.modules.user.entity.User;
import tech.hading.shortvideo.admin.modules.user.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** 普通用户个人中心服务：资料、密码、关注、历史播放、点赞与注销。 */
@Service
@RequiredArgsConstructor
public class UserPortalService {

    private static final RowMapper<UserVideoItemVO> VIDEO_ITEM_MAPPER = (rs, rowNum) -> {
        UserVideoItemVO item = new UserVideoItemVO();
        item.setId(rs.getLong("id"));
        item.setTitle(rs.getString("title"));
        item.setDescription(rs.getString("description"));
        item.setCoverUrl(rs.getString("cover_url"));
        item.setPlayUrl(rs.getString("play_url"));
        long creatorId = rs.getLong("creator_id");
        item.setCreatorId(rs.wasNull() ? null : creatorId);
        item.setCreatorName(rs.getString("creator_name"));
        item.setViewCount(rs.getLong("view_count"));
        item.setLikeCount(rs.getLong("like_count"));
        item.setCommentCount(rs.getLong("comment_count"));
        java.sql.Timestamp action = rs.getTimestamp("action_at");
        item.setActionAt(action == null ? null : action.toLocalDateTime());
        return item;
    };

    private final JdbcTemplate jdbcTemplate;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public UserProfileVO profile(Long userId) {
        User user = requireUser(userId);
        UserProfileVO vo = new UserProfileVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setNickname(user.getNickname());
        vo.setAvatar(user.getAvatar());
        vo.setPhone(user.getPhone());
        vo.setEmail(user.getEmail());
        vo.setCreatedAt(user.getCreatedAt());

        vo.setFollowingCount(count("SELECT COUNT(*) FROM follows WHERE follower_id = ?", userId));
        vo.setFollowerCount(count("SELECT COUNT(*) FROM follows WHERE followee_id = ?", userId));
        vo.setLikeCount(count("SELECT COUNT(*) FROM likes WHERE user_id = ?", userId));
        vo.setHistoryCount(count("SELECT COUNT(*) FROM play_history WHERE user_id = ?", userId));
        vo.setFavoriteCount(count("SELECT COUNT(*) FROM favorites WHERE user_id = ?", userId));

        vo.setRecentFollowing(jdbcTemplate.query(
                "SELECT u.id, u.nickname, u.avatar, f.created_at AS followed_at " +
                        "FROM follows f JOIN users u ON u.id = f.followee_id " +
                        "WHERE f.follower_id = ? ORDER BY f.created_at DESC LIMIT 8",
                (rs, rowNum) -> {
                    UserProfileVO.FollowItem item = new UserProfileVO.FollowItem();
                    item.setId(rs.getLong("id"));
                    item.setNickname(rs.getString("nickname"));
                    item.setAvatar(rs.getString("avatar"));
                    java.sql.Timestamp ts = rs.getTimestamp("followed_at");
                    item.setFollowedAt(ts == null ? null : ts.toLocalDateTime());
                    return item;
                }, userId));
        return vo;
    }

    public void updateProfile(Long userId, ProfileUpdateRequest request) {
        User user = requireUser(userId);
        if (request.getNickname() != null) user.setNickname(request.getNickname().trim());
        if (request.getAvatar() != null) user.setAvatar(request.getAvatar().trim());
        if (request.getPhone() != null) user.setPhone(request.getPhone().trim());
        if (request.getEmail() != null) user.setEmail(request.getEmail().trim());
        userMapper.updateById(user);
    }

    public void changePassword(Long userId, PasswordChangeRequest request) {
        User user = requireUser(userId);
        if (!passwordEncoder.matches(request.getOldPassword(), user.getPasswordHash())) {
            throw BusinessException.of(ErrorCode.PARAM_ERROR, "原密码不正确");
        }
        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        userMapper.updateById(user);
    }

    /** 注销：禁用账号并清空个人信息，释放用户名占用。 */
    @Transactional
    public void closeAccount(Long userId) {
        User user = requireUser(userId);
        user.setStatus(0);
        user.setNickname(null);
        user.setAvatar(null);
        user.setPhone(null);
        user.setEmail(null);
        user.setUsername("closed_" + userId + "_" + System.currentTimeMillis());
        userMapper.updateById(user);
        jdbcTemplate.update("DELETE FROM follows WHERE follower_id = ? OR followee_id = ?", userId, userId);
        jdbcTemplate.update("DELETE FROM likes WHERE user_id = ?", userId);
        jdbcTemplate.update("DELETE FROM favorites WHERE user_id = ?", userId);
        jdbcTemplate.update("DELETE FROM play_history WHERE user_id = ?", userId);
    }

    public List<UserVideoItemVO> history(Long userId, int limit, int offset) {
        return jdbcTemplate.query(
                "SELECT v.id, v.title, v.description, v.cover_url, v.play_url, v.creator_id, " +
                        "u.nickname AS creator_name, v.view_count, v.like_count, v.comment_count, " +
                        "h.played_at AS action_at FROM play_history h " +
                        "JOIN videos v ON v.id = h.video_id " +
                        "LEFT JOIN users u ON u.id = v.creator_id " +
                        "WHERE h.user_id = ? ORDER BY h.played_at DESC LIMIT ? OFFSET ?",
                VIDEO_ITEM_MAPPER, userId, limit, offset);
    }

    public List<UserVideoItemVO> likedVideos(Long userId, int limit, int offset) {
        return jdbcTemplate.query(
                "SELECT v.id, v.title, v.description, v.cover_url, v.play_url, v.creator_id, " +
                        "u.nickname AS creator_name, v.view_count, v.like_count, v.comment_count, " +
                        "l.created_at AS action_at FROM likes l " +
                        "JOIN videos v ON v.id = l.video_id " +
                        "LEFT JOIN users u ON u.id = v.creator_id " +
                        "WHERE l.user_id = ? ORDER BY l.created_at DESC LIMIT ? OFFSET ?",
                VIDEO_ITEM_MAPPER, userId, limit, offset);
    }

    /** 上报播放历史：同一视频重复播放只更新最近时间。 */
    public void recordHistory(Long userId, Long videoId) {
        jdbcTemplate.update(
                "INSERT INTO play_history (user_id, video_id, played_at) VALUES (?, ?, CURRENT_TIMESTAMP) " +
                        "ON CONFLICT (user_id, video_id) DO UPDATE SET played_at = CURRENT_TIMESTAMP",
                userId, videoId);
    }

    public void clearHistory(Long userId) {
        jdbcTemplate.update("DELETE FROM play_history WHERE user_id = ?", userId);
    }

    public void unfollow(Long userId, Long targetUserId) {
        jdbcTemplate.update("DELETE FROM follows WHERE follower_id = ? AND followee_id = ?", userId, targetUserId);
    }

    private User requireUser(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw BusinessException.of(ErrorCode.USER_NOT_FOUND);
        }
        return user;
    }

    private long count(String sql, Long userId) {
        Long result = jdbcTemplate.queryForObject(sql, Long.class, userId);
        return result == null ? 0L : result;
    }
}

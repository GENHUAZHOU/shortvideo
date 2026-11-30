package tech.hading.shortvideo.admin.modules.comment.service;

import tech.hading.shortvideo.admin.common.BusinessException;
import tech.hading.shortvideo.admin.common.ErrorCode;
import tech.hading.shortvideo.admin.modules.comment.entity.Comment;
import tech.hading.shortvideo.admin.security.SecurityUser;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

/** 评论服务：发表、隐藏、删除与后台检索，基于 JDBC 聚合查询。 */
@Service
@RequiredArgsConstructor
public class CommentService {

    private static final RowMapper<Comment> ROW_MAPPER = (rs, rowNum) -> {
        Comment c = new Comment();
        c.setId(rs.getLong("id"));
        c.setVideoId(rs.getLong("video_id"));
        c.setUserId(rs.getLong("user_id"));
        long parentId = rs.getLong("parent_id");
        c.setParentId(rs.wasNull() ? null : parentId);
        c.setContent(rs.getString("content"));
        c.setLikeCount(rs.getInt("like_count"));
        c.setStatus(rs.getInt("status"));
        c.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        String nickname = rs.getString("nickname");
        if (nickname != null) {
            c.setNickname(nickname);
            c.setAvatar(rs.getString("avatar"));
        }
        String title = rs.getString("title");
        if (title != null) {
            c.setVideoTitle(title);
        }
        return c;
    };

    private final JdbcTemplate jdbcTemplate;

    /** 按视频分页查询评论（关联用户昵称头像）。 */
    public List<Comment> listByVideo(Long videoId, int limit, int offset) {
        return jdbcTemplate.query(
                "SELECT c.*, u.nickname, u.avatar FROM comments c " +
                        "LEFT JOIN users u ON u.id = c.user_id " +
                        "WHERE c.video_id = ? AND c.status = 1 " +
                        "ORDER BY c.created_at DESC LIMIT ? OFFSET ?",
                ROW_MAPPER, videoId, limit, offset);
    }

    /** 管理端按关键词检索评论。 */
    public List<Comment> search(String keyword, Integer status, int limit, int offset) {
        StringBuilder sql = new StringBuilder(
                "SELECT c.*, u.nickname, u.avatar, v.title FROM comments c " +
                        "LEFT JOIN users u ON u.id = c.user_id " +
                        "LEFT JOIN videos v ON v.id = c.video_id WHERE 1=1 ");
        java.util.List<Object> args = new java.util.ArrayList<>();
        if (StringUtils.hasText(keyword)) {
            sql.append("AND c.content LIKE ? ");
            args.add("%" + keyword + "%");
        }
        if (status != null) {
            sql.append("AND c.status = ? ");
            args.add(status);
        }
        sql.append("ORDER BY c.created_at DESC LIMIT ? OFFSET ? ");
        args.add(limit);
        args.add(offset);
        return jdbcTemplate.query(sql.toString(), ROW_MAPPER, args.toArray());
    }

    /** 创作者查看自己所有视频下的评论。 */
    public List<Comment> listByCreator(Long creatorId, int limit, int offset) {
        return jdbcTemplate.query(
                "SELECT c.*, u.nickname, u.avatar, v.title FROM comments c " +
                        "JOIN videos v ON v.id = c.video_id " +
                        "LEFT JOIN users u ON u.id = c.user_id " +
                        "WHERE v.creator_id = ? ORDER BY c.created_at DESC LIMIT ? OFFSET ?",
                ROW_MAPPER, creatorId, limit, offset);
    }

    @Transactional
    public Long add(Long videoId, SecurityUser user, String content, Long parentId) {
        if (!StringUtils.hasText(content)) {
            throw BusinessException.of(ErrorCode.PARAM_ERROR, "评论内容不能为空");
        }
        Long id = jdbcTemplate.queryForObject(
                "INSERT INTO comments (video_id, user_id, parent_id, content, like_count, status) " +
                        "VALUES (?, ?, ?, ?, 0, 1) RETURNING id",
                Long.class, videoId, user.getUserId(), parentId, content);
        jdbcTemplate.update("UPDATE videos SET comment_count = comment_count + 1 WHERE id = ?", videoId);
        return id;
    }

    @Transactional
    public void hide(Long id) {
        Long videoId = jdbcTemplate.queryForObject(
                "UPDATE comments SET status = 0 WHERE id = ? RETURNING video_id", Long.class, id);
        if (videoId != null) {
            jdbcTemplate.update("UPDATE videos SET comment_count = GREATEST(comment_count - 1, 0) WHERE id = ?", videoId);
        }
    }

    @Transactional
    public void remove(Long id) {
        Long videoId = jdbcTemplate.queryForObject(
                "DELETE FROM comments WHERE id = ? RETURNING video_id", Long.class, id);
        if (videoId != null) {
            jdbcTemplate.update("UPDATE videos SET comment_count = GREATEST(comment_count - 1, 0) WHERE id = ?", videoId);
        }
    }
}

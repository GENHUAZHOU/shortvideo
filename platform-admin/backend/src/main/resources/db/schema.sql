-- =============================================================
-- 短视频平台 PostgreSQL 初始化脚本
-- 顺序：用户/分类/标签 -> 视频 -> 互动/审核/通知/配置 -> 统计
-- 所有表均使用 BIGSERIAL 主键，时间字段默认数据库当前时间
-- =============================================================

-- ---------------------------- 用户表 ----------------------------
CREATE TABLE IF NOT EXISTS users (
    id            BIGSERIAL PRIMARY KEY,
    username      VARCHAR(64)  NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    nickname      VARCHAR(64),
    avatar        VARCHAR(512),
    phone         VARCHAR(20),
    email         VARCHAR(128),
    role          VARCHAR(128) NOT NULL DEFAULT 'USER',  -- 多个角色用逗号分隔
    status        SMALLINT     NOT NULL DEFAULT 1,        -- 1-正常 0-禁用
    created_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);
COMMENT ON TABLE users IS '平台用户：管理员、创作者、普通观众';
COMMENT ON COLUMN users.role IS '角色列表，逗号分隔：ADMIN,CREATOR,USER';
COMMENT ON COLUMN users.status IS '账号状态：1-正常，0-禁用';
CREATE INDEX IF NOT EXISTS idx_users_username ON users (username);
CREATE INDEX IF NOT EXISTS idx_users_status_created ON users (status, created_at DESC);
CREATE INDEX IF NOT EXISTS idx_users_role ON users (role);

-- ---------------------------- 分类表 ----------------------------
CREATE TABLE IF NOT EXISTS categories (
    id         BIGSERIAL PRIMARY KEY,
    name       VARCHAR(64)  NOT NULL,
    parent_id  BIGINT       NOT NULL DEFAULT 0,           -- 0 表示一级分类
    icon       VARCHAR(255),
    sort       INTEGER      NOT NULL DEFAULT 0,
    status     SMALLINT     NOT NULL DEFAULT 1,
    created_at TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);
COMMENT ON TABLE categories IS '视频分类，支持两级树形结构';
COMMENT ON COLUMN categories.parent_id IS '父分类 id，0 表示顶级（为允许 0 根节点，此处不建立外键）';
CREATE INDEX IF NOT EXISTS idx_categories_parent_sort ON categories (parent_id, sort);

-- ---------------------------- 标签表 ----------------------------
CREATE TABLE IF NOT EXISTS tags (
    id         BIGSERIAL PRIMARY KEY,
    name       VARCHAR(64) NOT NULL UNIQUE,
    use_count  INTEGER     NOT NULL DEFAULT 0,
    created_at TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP
);
COMMENT ON TABLE tags IS '视频标签';
CREATE INDEX IF NOT EXISTS idx_tags_name ON tags (name);

-- ---------------------------- 视频表 ----------------------------
CREATE TABLE IF NOT EXISTS videos (
    id                BIGSERIAL PRIMARY KEY,
    creator_id        BIGINT       NOT NULL,
    title             VARCHAR(255) NOT NULL,
    description       TEXT,
    category_id       BIGINT,
    cover_url         VARCHAR(512),
    object_name       VARCHAR(512),                       -- MinIO 原始对象名
    play_url          VARCHAR(512),                       -- 转码后播放地址/HLS
    duration          INTEGER      NOT NULL DEFAULT 0,     -- 秒
    width             INTEGER,
    height            INTEGER,
    size              BIGINT       NOT NULL DEFAULT 0,     -- 字节
    status            SMALLINT     NOT NULL DEFAULT 0,     -- 0草稿 1转码中 2待审 3已发布 4驳回 5下架
    transcode_progress INTEGER     NOT NULL DEFAULT 0,     -- 0-100
    view_count        BIGINT       NOT NULL DEFAULT 0,
    like_count        BIGINT       NOT NULL DEFAULT 0,
    favorite_count    BIGINT       NOT NULL DEFAULT 0,
    comment_count     BIGINT       NOT NULL DEFAULT 0,
    share_count       BIGINT       NOT NULL DEFAULT 0,
    created_at        TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at        TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_videos_creator FOREIGN KEY (creator_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT fk_videos_category FOREIGN KEY (category_id) REFERENCES categories (id) ON DELETE SET NULL
);
COMMENT ON TABLE videos IS '视频主表，记录媒体信息、状态与互动计数';
COMMENT ON COLUMN videos.status IS '状态：0草稿 1转码中 2待审核 3已发布 4审核驳回 5已下架';
COMMENT ON COLUMN videos.object_name IS 'MinIO 对象名，用于生成预签名播放地址';
CREATE INDEX IF NOT EXISTS idx_videos_creator_status ON videos (creator_id, status, created_at DESC);
CREATE INDEX IF NOT EXISTS idx_videos_status_hot ON videos (status, like_count DESC, view_count DESC);
CREATE INDEX IF NOT EXISTS idx_videos_category ON videos (category_id) WHERE category_id IS NOT NULL;
CREATE INDEX IF NOT EXISTS idx_videos_created ON videos (created_at DESC);

-- ---------------------------- 视频-标签关联 ----------------------------
CREATE TABLE IF NOT EXISTS video_tags (
    video_id BIGINT NOT NULL,
    tag_id   BIGINT NOT NULL,
    PRIMARY KEY (video_id, tag_id),
    CONSTRAINT fk_video_tags_video FOREIGN KEY (video_id) REFERENCES videos (id) ON DELETE CASCADE,
    CONSTRAINT fk_video_tags_tag FOREIGN KEY (tag_id) REFERENCES tags (id) ON DELETE CASCADE
);
COMMENT ON TABLE video_tags IS '视频与标签多对多关联';
CREATE INDEX IF NOT EXISTS idx_video_tags_tag ON video_tags (tag_id);

-- ---------------------------- 转码任务表 ----------------------------
CREATE TABLE IF NOT EXISTS video_transcode_tasks (
    id            BIGSERIAL PRIMARY KEY,
    video_id      BIGINT       NOT NULL,
    source_object VARCHAR(512) NOT NULL,
    output_object VARCHAR(512),
    status        SMALLINT     NOT NULL DEFAULT 0,         -- 0排队 1处理中 2成功 3失败
    progress      INTEGER      NOT NULL DEFAULT 0,
    error_message TEXT,
    created_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_transcode_video FOREIGN KEY (video_id) REFERENCES videos (id) ON DELETE CASCADE
);
COMMENT ON TABLE video_transcode_tasks IS 'FFmpeg 转码任务队列记录';
CREATE INDEX IF NOT EXISTS idx_transcode_video ON video_transcode_tasks (video_id, status);

-- ---------------------------- 评论表 ----------------------------
CREATE TABLE IF NOT EXISTS comments (
    id         BIGSERIAL PRIMARY KEY,
    video_id   BIGINT       NOT NULL,
    user_id    BIGINT       NOT NULL,
    parent_id  BIGINT,                                    -- NULL 表示顶层评论
    content    VARCHAR(500) NOT NULL,
    like_count INTEGER      NOT NULL DEFAULT 0,
    status     SMALLINT     NOT NULL DEFAULT 1,           -- 1-正常 0-隐藏
    created_at TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_comments_video FOREIGN KEY (video_id) REFERENCES videos (id) ON DELETE CASCADE,
    CONSTRAINT fk_comments_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT fk_comments_parent FOREIGN KEY (parent_id) REFERENCES comments (id) ON DELETE CASCADE
);
COMMENT ON TABLE comments IS '视频评论，支持楼中楼回复';
CREATE INDEX IF NOT EXISTS idx_comments_video_created ON comments (video_id, status, created_at DESC);
CREATE INDEX IF NOT EXISTS idx_comments_user ON comments (user_id);

-- ---------------------------- 点赞表 ----------------------------
CREATE TABLE IF NOT EXISTS likes (
    id         BIGSERIAL PRIMARY KEY,
    user_id    BIGINT    NOT NULL,
    video_id   BIGINT    NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_like_user_video UNIQUE (user_id, video_id),
    CONSTRAINT fk_likes_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT fk_likes_video FOREIGN KEY (video_id) REFERENCES videos (id) ON DELETE CASCADE
);
COMMENT ON TABLE likes IS '视频点赞记录，用户与视频唯一';
CREATE INDEX IF NOT EXISTS idx_likes_video ON likes (video_id);

-- ---------------------------- 播放历史表 ----------------------------
CREATE TABLE IF NOT EXISTS play_history (
    id         BIGSERIAL PRIMARY KEY,
    user_id    BIGINT    NOT NULL,
    video_id   BIGINT    NOT NULL,
    played_at  TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_play_user_video UNIQUE (user_id, video_id),
    CONSTRAINT fk_play_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT fk_play_video FOREIGN KEY (video_id) REFERENCES videos (id) ON DELETE CASCADE
);
COMMENT ON TABLE play_history IS '用户视频播放历史，最近播放时间以 played_at 记录';
CREATE INDEX IF NOT EXISTS idx_play_user_played ON play_history (user_id, played_at DESC);

-- ---------------------------- 收藏表 ----------------------------
CREATE TABLE IF NOT EXISTS favorites (
    id         BIGSERIAL PRIMARY KEY,
    user_id    BIGINT    NOT NULL,
    video_id   BIGINT    NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_favorite_user_video UNIQUE (user_id, video_id),
    CONSTRAINT fk_favorites_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT fk_favorites_video FOREIGN KEY (video_id) REFERENCES videos (id) ON DELETE CASCADE
);
COMMENT ON TABLE favorites IS '视频收藏记录';
CREATE INDEX IF NOT EXISTS idx_favorites_video ON favorites (video_id);

-- ---------------------------- 关注表 ----------------------------
CREATE TABLE IF NOT EXISTS follows (
    id          BIGSERIAL PRIMARY KEY,
    follower_id BIGINT    NOT NULL,                       -- 关注人
    followee_id BIGINT    NOT NULL,                       -- 被关注人
    created_at  TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_follow_pair UNIQUE (follower_id, followee_id),
    CONSTRAINT chk_no_self_follow CHECK (follower_id <> followee_id),
    CONSTRAINT fk_follows_follower FOREIGN KEY (follower_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT fk_follows_followee FOREIGN KEY (followee_id) REFERENCES users (id) ON DELETE CASCADE
);
COMMENT ON TABLE follows IS '用户关注关系';
CREATE INDEX IF NOT EXISTS idx_follows_followee ON follows (followee_id, created_at DESC);

-- ---------------------------- 审核表 ----------------------------
CREATE TABLE IF NOT EXISTS audits (
    id          BIGSERIAL PRIMARY KEY,
    target_type VARCHAR(32) NOT NULL,                     -- VIDEO / COMMENT
    target_id   BIGINT      NOT NULL,
    auditor_id  BIGINT,
    status      SMALLINT    NOT NULL,                     -- 1-通过 0-驳回
    reason      VARCHAR(500),
    created_at  TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_audits_auditor FOREIGN KEY (auditor_id) REFERENCES users (id) ON DELETE SET NULL
);
COMMENT ON TABLE audits IS '内容审核记录';
CREATE INDEX IF NOT EXISTS idx_audits_target ON audits (target_type, target_id);
CREATE INDEX IF NOT EXISTS idx_audits_created ON audits (created_at DESC);

-- ---------------------------- 通知表 ----------------------------
CREATE TABLE IF NOT EXISTS notifications (
    id         BIGSERIAL PRIMARY KEY,
    user_id    BIGINT       NOT NULL,
    type       VARCHAR(32)  NOT NULL,                     -- SYSTEM/AUDIT/LIKE/COMMENT/FOLLOW
    title      VARCHAR(128) NOT NULL,
    content    VARCHAR(500),
    is_read    SMALLINT     NOT NULL DEFAULT 0,
    related_id BIGINT,
    created_at TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_notifications_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
);
COMMENT ON TABLE notifications IS '站内消息通知';
CREATE INDEX IF NOT EXISTS idx_notifications_user_read ON notifications (user_id, is_read, created_at DESC);

-- ---------------------------- 系统配置表 ----------------------------
CREATE TABLE IF NOT EXISTS system_configs (
    id           BIGSERIAL PRIMARY KEY,
    config_key   VARCHAR(128) NOT NULL UNIQUE,
    config_value TEXT,
    remark       VARCHAR(255),
    updated_at   TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);
COMMENT ON TABLE system_configs IS '系统 KV 配置';
CREATE INDEX IF NOT EXISTS idx_system_configs_key ON system_configs (config_key);

-- ---------------------------- 每日统计聚合表 ----------------------------
CREATE TABLE IF NOT EXISTS video_stats_daily (
    video_id       BIGINT   NOT NULL,
    stat_date      DATE     NOT NULL,
    view_count     BIGINT   NOT NULL DEFAULT 0,
    like_count     BIGINT   NOT NULL DEFAULT 0,
    favorite_count BIGINT   NOT NULL DEFAULT 0,
    comment_count  BIGINT   NOT NULL DEFAULT 0,
    share_count    BIGINT   NOT NULL DEFAULT 0,
    PRIMARY KEY (video_id, stat_date),
    CONSTRAINT fk_stats_video FOREIGN KEY (video_id) REFERENCES videos (id) ON DELETE CASCADE
);
COMMENT ON TABLE video_stats_daily IS '视频每日互动增量快照，供趋势图聚合';
CREATE INDEX IF NOT EXISTS idx_stats_date ON video_stats_daily (stat_date DESC);

-- ---------------------------- 初始化数据 ----------------------------
-- 默认管理员 admin / 123456（BCrypt），首次部署后可修改密码
INSERT INTO users (username, password_hash, nickname, role, status)
SELECT 'admin', '$2a$10$G/C5s2xHM41xpoeKlrnodOqyg0iSmhAmeaFSTPyGI6/4yw3AtS7P.', '系统管理员', 'ADMIN', 1
WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'admin');

-- 演示账号，便于分别体验三类用户的主页
INSERT INTO users (username, password_hash, nickname, role, status)
SELECT 'creator', '$2a$10$sf.YNLUGk5Oinewk2THdnOjnttBzSDDabnXXRMFB5l5DNRwKRg6eC', '演示创作者', 'CREATOR', 1
WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'creator');

INSERT INTO users (username, password_hash, nickname, role, status)
SELECT 'user', '$2a$10$x.pq7mmzdoiSRf19K7t.KOFOddJT8lXkRR2VJMexaw9qCYEeGrEJ2', '演示观众', 'USER', 1
WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'user');

INSERT INTO categories (name, parent_id, sort, status)
SELECT '推荐', 0, 0, 1 WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name = '推荐');
INSERT INTO categories (name, parent_id, sort, status)
SELECT '生活', 0, 1, 1 WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name = '生活');
INSERT INTO categories (name, parent_id, sort, status)
SELECT '美食', 0, 2, 1 WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name = '美食');
INSERT INTO categories (name, parent_id, sort, status)
SELECT '旅行', 0, 3, 1 WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name = '旅行');
INSERT INTO categories (name, parent_id, sort, status)
SELECT '科技', 0, 4, 1 WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name = '科技');

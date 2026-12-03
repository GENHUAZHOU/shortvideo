package tech.hading.shortvideo.admin.security;

/**
 * 登录体系：管理端（管理员/创作者）与用户端（普通用户）使用不同 JWT 密钥与 Redis 命名空间，完全隔离。
 */
public enum AuthSystem {
    /** 管理端：管理员、创作者。 */
    ADMIN,
    /** 用户端：普通用户。 */
    USER
}

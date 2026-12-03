package tech.hading.shortvideo.admin.security;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 登录态封装：用户主体 + JWT 令牌元数据。
 * 可整体存入 Redis 实现主动下线、令牌刷新。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginUser implements Serializable {

    private SecurityUser user;
    /** 用户类别：管理员、创作者、普通用户；多角色以逗号分隔。 */
    private String userType;
    private String token;
    private Long loginTime;
    private Long expireTime;

    public static LoginUser of(SecurityUser user, String token, long ttlMillis, String userType) {
        long now = System.currentTimeMillis();
        return LoginUser.builder()
                .user(user)
                .token(token)
                .userType(userType)
                .loginTime(now)
                .expireTime(now + ttlMillis)
                .build();
    }
}

package tech.hading.shortvideo.admin.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

/**
 * JWT 令牌生成器与解析器（基于 jjwt 0.12.x）。
 * <p>管理端与用户端使用不同密钥签名，令牌无法跨体系互换。</p>
 */
@Data
@Component
@ConfigurationProperties(prefix = "jwt")
public class JwtTokenProvider {

    /** 管理端密钥（HS256 至少 32 字节），请在生产环境通过环境变量覆盖。 */
    private String adminSecret = "shortvideo-admin-secret-key-please-override";
    /** 用户端密钥（HS256 至少 32 字节），请在生产环境通过环境变量覆盖。 */
    private String userSecret = "shortvideo-user-secret-key-please-override";
    /** 访问令牌有效期，默认 2 小时。 */
    private long expirationMs = 2 * 60 * 60 * 1000L;
    /** 刷新令牌有效期，默认 7 天。 */
    private long refreshExpirationMs = 7 * 24 * 60 * 60 * 1000L;

    private SecretKey adminKey() {
        return Keys.hmacShaKeyFor(adminSecret.getBytes(StandardCharsets.UTF_8));
    }

    private SecretKey userKey() {
        return Keys.hmacShaKeyFor(userSecret.getBytes(StandardCharsets.UTF_8));
    }

    private SecretKey keyFor(AuthSystem system) {
        return system == AuthSystem.ADMIN ? adminKey() : userKey();
    }

    /** 生成访问令牌，携带用户 id、用户名、角色、权限与所属体系。 */
    public String createToken(SecurityUser user, AuthSystem system) {
        long now = System.currentTimeMillis();
        return Jwts.builder()
                .subject(String.valueOf(user.getUserId()))
                .claim("username", user.getUsername())
                .claim("roles", String.join(",", user.getRoles()))
                .claim("permissions", String.join(",", user.getPermissions()))
                .claim("sys", system.name())
                .issuedAt(new Date(now))
                .expiration(new Date(now + expirationMs))
                .signWith(keyFor(system))
                .compact();
    }

    /** 生成刷新令牌，仅携带用户 id 与所属体系，有效期更长。 */
    public String createRefreshToken(SecurityUser user, AuthSystem system) {
        long now = System.currentTimeMillis();
        return Jwts.builder()
                .subject(String.valueOf(user.getUserId()))
                .claim("type", "refresh")
                .claim("sys", system.name())
                .issuedAt(new Date(now))
                .expiration(new Date(now + refreshExpirationMs))
                .signWith(keyFor(system))
                .compact();
    }

    /** 依次用两个体系的密钥尝试解析，判断令牌归属体系；均失败抛出 JwtException。 */
    public AuthSystem resolveSystem(String token) {
        try {
            parseWith(adminKey(), token);
            return AuthSystem.ADMIN;
        } catch (JwtException | IllegalArgumentException ignored) {
            // 尝试用户端密钥
        }
        try {
            parseWith(userKey(), token);
            return AuthSystem.USER;
        } catch (JwtException | IllegalArgumentException e) {
            throw new JwtException("令牌无法被任一体系密钥解析");
        }
    }

    /** 按指定体系校验令牌合法性；非法或过期均返回 false。 */
    public boolean validate(String token, AuthSystem system) {
        try {
            parseClaims(token, system);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    /** 按指定体系解析令牌载荷。 */
    public Claims parseClaims(String token, AuthSystem system) {
        return parseWith(keyFor(system), token);
    }

    public Long getUserId(String token, AuthSystem system) {
        String sub = parseClaims(token, system).getSubject();
        return Long.valueOf(sub);
    }

    /** 从令牌还原出可注入 SecurityContext 的用户主体。 */
    public SecurityUser resolveUser(String token, AuthSystem system) {
        Claims claims = parseClaims(token, system);
        Long userId = Long.valueOf(claims.getSubject());
        String username = claims.get("username", String.class);
        List<String> roles = split(claims.get("roles", String.class));
        List<String> permissions = split(claims.get("permissions", String.class));
        return SecurityUser.builder()
                .userId(userId)
                .username(username)
                .roles(roles)
                .permissions(permissions)
                .enabled(true)
                .accountNonLocked(true)
                .build();
    }

    public boolean isExpired(String token, AuthSystem system) {
        try {
            parseClaims(token, system);
            return false;
        } catch (ExpiredJwtException e) {
            return true;
        }
    }

    private Claims parseWith(SecretKey key, String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    private List<String> split(String value) {
        if (value == null || value.isBlank()) {
            return List.of();
        }
        return Arrays.stream(value.split(",")).filter(s -> !s.isBlank()).toList();
    }
}

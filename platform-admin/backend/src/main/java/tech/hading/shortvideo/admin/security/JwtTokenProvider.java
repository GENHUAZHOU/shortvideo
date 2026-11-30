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
 */
@Data
@Component
@ConfigurationProperties(prefix = "jwt")
public class JwtTokenProvider {

    /** HS256 至少要求 32 字节密钥，请在生产环境通过环境变量覆盖。 */
    private String secret = "shortvideo-default-secret-key-please-override-in-env";
    /** 访问令牌有效期，默认 2 小时。 */
    private long expirationMs = 2 * 60 * 60 * 1000L;
    /** 刷新令牌有效期，默认 7 天。 */
    private long refreshExpirationMs = 7 * 24 * 60 * 60 * 1000L;

    private SecretKey key() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    /** 生成访问令牌，携带用户 id、用户名、角色与权限。 */
    public String createToken(SecurityUser user) {
        long now = System.currentTimeMillis();
        return Jwts.builder()
                .subject(String.valueOf(user.getUserId()))
                .claim("username", user.getUsername())
                .claim("roles", String.join(",", user.getRoles()))
                .claim("permissions", String.join(",", user.getPermissions()))
                .issuedAt(new Date(now))
                .expiration(new Date(now + expirationMs))
                .signWith(key())
                .compact();
    }

    /** 生成刷新令牌，仅携带用户 id，有效期更长。 */
    public String createRefreshToken(SecurityUser user) {
        long now = System.currentTimeMillis();
        return Jwts.builder()
                .subject(String.valueOf(user.getUserId()))
                .claim("type", "refresh")
                .issuedAt(new Date(now))
                .expiration(new Date(now + refreshExpirationMs))
                .signWith(key())
                .compact();
    }

    /** 校验令牌合法性；非法或过期均抛出 JwtException。 */
    public Claims parseClaims(String token) {
        return Jwts.parser()
                .verifyWith(key())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public boolean validate(String token) {
        try {
            parseClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    public Long getUserId(String token) {
        String sub = parseClaims(token).getSubject();
        return Long.valueOf(sub);
    }

    /** 从令牌还原出可注入 SecurityContext 的用户主体。 */
    public SecurityUser resolveUser(String token) {
        Claims claims = parseClaims(token);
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

    public boolean isExpired(String token) {
        try {
            parseClaims(token);
            return false;
        } catch (ExpiredJwtException e) {
            return true;
        }
    }

    private List<String> split(String value) {
        if (value == null || value.isBlank()) {
            return List.of();
        }
        return Arrays.stream(value.split(",")).filter(s -> !s.isBlank()).toList();
    }
}

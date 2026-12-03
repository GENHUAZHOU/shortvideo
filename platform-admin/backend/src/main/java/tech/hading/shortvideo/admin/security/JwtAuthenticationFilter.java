package tech.hading.shortvideo.admin.security;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * JWT 认证过滤器：从 Authorization 请求头解析令牌并注入 SecurityContext。
 * <p>登出时令牌写入 Redis 黑名单，本过滤器优先校验黑名单实现主动失效。</p>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    public static final String AUTH_HEADER = "Authorization";
    public static final String BEARER_PREFIX = "Bearer ";
    public static final String BLACKLIST_PREFIX = "jwt:blacklist:";

    private final JwtTokenProvider tokenProvider;
    private final StringRedisTemplate stringRedisTemplate;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String token = resolveToken(request);
        if (StringUtils.hasText(token) && SecurityContextHolder.getContext().getAuthentication() == null) {
            try {
                if (Boolean.TRUE.equals(stringRedisTemplate.hasKey(BLACKLIST_PREFIX + token))) {
                    log.debug("令牌已失效（黑名单）: {}", token.substring(0, Math.min(12, token.length())));
                } else {
                    SecurityUser user = resolveBySystem(token, request.getRequestURI());
                    if (user != null) {
                        UsernamePasswordAuthenticationToken authentication =
                                new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities());
                        authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                        SecurityContextHolder.getContext().setAuthentication(authentication);
                    }
                }
            } catch (JwtException | IllegalArgumentException e) {
                log.debug("JWT 解析失败，按未登录处理: {}", e.getMessage());
                SecurityContextHolder.clearContext();
            }
        }
        filterChain.doFilter(request, response);
    }

    /**
     * 按请求路径选择密钥体系解析令牌：
     * 管理端/创作端路径仅接受管理端令牌，用户端路径仅接受用户端令牌，
     * 其余路径（如认证相关接口）依次尝试两个体系，实现令牌无法跨体系互换。
     */
    private SecurityUser resolveBySystem(String token, String uri) {
        AuthSystem fixed = systemForPath(uri);
        if (fixed != null) {
            return tokenProvider.validate(token, fixed) ? tokenProvider.resolveUser(token, fixed) : null;
        }
        AuthSystem resolved = tokenProvider.resolveSystem(token);
        return tokenProvider.resolveUser(token, resolved);
    }

    private AuthSystem systemForPath(String path) {
        if (path.startsWith("/api/user/")) {
            return AuthSystem.USER;
        }
        if (path.startsWith("/api/admin/") || path.startsWith("/api/creator/")) {
            return AuthSystem.ADMIN;
        }
        return null;
    }

    /** 支持标准 Bearer 头，也兼容前端直接传 token 的场景。 */
    private String resolveToken(HttpServletRequest request) {
        String bearer = request.getHeader(AUTH_HEADER);
        if (StringUtils.hasText(bearer)) {
            if (bearer.startsWith(BEARER_PREFIX)) {
                return bearer.substring(BEARER_PREFIX.length()).trim();
            }
            return bearer.trim();
        }
        return null;
    }
}

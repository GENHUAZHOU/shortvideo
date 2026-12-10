package tech.hading.shortvideo.admin.modules.auth.service;

import tech.hading.shortvideo.admin.common.BusinessException;
import tech.hading.shortvideo.admin.common.ErrorCode;
import tech.hading.shortvideo.admin.modules.auth.dto.LoginRequest;
import tech.hading.shortvideo.admin.modules.auth.dto.LoginResponse;
import tech.hading.shortvideo.admin.modules.auth.dto.RefreshTokenRequest;
import tech.hading.shortvideo.admin.modules.auth.dto.RegisterRequest;
import tech.hading.shortvideo.admin.modules.user.entity.User;
import tech.hading.shortvideo.admin.modules.user.mapper.UserMapper;
import tech.hading.shortvideo.admin.security.JwtTokenProvider;
import tech.hading.shortvideo.admin.security.LoginUser;
import tech.hading.shortvideo.admin.security.SecurityUser;
import tech.hading.shortvideo.admin.security.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/** 认证服务：登录、刷新令牌、登出、当前用户。统一登录体系，共用签名密钥与 Redis 命名空间。 */
@Service
@RequiredArgsConstructor
public class AuthService {

    private static final String LOGIN_PREFIX = "login:";

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;
    private final RedisTemplate<String, Object> redisTemplate;
    private final StringRedisTemplate stringRedisTemplate;

    /** 用户端登录：普通用户或创作者均可，禁止管理员跨端登录。 */
    public LoginResponse userLogin(LoginRequest request) {
        return authenticate(request, roles -> (roles.contains("USER") || roles.contains("CREATOR"))
                && !roles.contains("ADMIN"));
    }

    /** 管理端登录：仅管理员。 */
    public LoginResponse adminLogin(LoginRequest request) {
        return authenticate(request, roles -> roles.contains("ADMIN"));
    }

    private LoginResponse authenticate(LoginRequest request, Predicate<List<String>> roleMatcher) {
        User user = userMapper.selectByUsername(request.getUsername());
        if (user == null) {
            throw BusinessException.of(ErrorCode.LOGIN_FAILED);
        }
        if (user.getStatus() == null || user.getStatus() != 1) {
            throw BusinessException.of(ErrorCode.USER_DISABLED);
        }
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw BusinessException.of(ErrorCode.LOGIN_FAILED);
        }
        SecurityUser principal = buildSecurityUser(user);
        if (!roleMatcher.test(principal.getRoles())) {
            throw BusinessException.of(ErrorCode.LOGIN_FAILED);
        }
        return issueTokens(principal);
    }

    /** 普通用户注册：固定 USER 角色，注册成功后直接登录。 */
    public LoginResponse register(RegisterRequest request) {
        String username = request.getUsername().trim();
        if (userMapper.selectByUsername(username) != null) {
            throw BusinessException.of(ErrorCode.USER_EXISTS);
        }
        User user = new User();
        user.setUsername(username);
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setNickname(StringUtils.hasText(request.getNickname())
                ? request.getNickname().trim() : username);
        user.setRole("USER");
        user.setStatus(1);
        userMapper.insert(user);
        return issueTokens(buildSecurityUser(user));
    }

    /** 刷新令牌：校验 refresh token 并重新签发访问令牌。 */
    public LoginResponse refresh(RefreshTokenRequest request) {
        String token = request.getRefreshToken();
        if (!tokenProvider.validate(token)) {
            throw BusinessException.of(ErrorCode.TOKEN_INVALID);
        }
        Long userId = tokenProvider.getUserId(token);
        User user = userMapper.selectById(userId);
        if (user == null || user.getStatus() == null || user.getStatus() != 1) {
            throw BusinessException.of(ErrorCode.USER_DISABLED);
        }
        return issueTokens(buildSecurityUser(user));
    }

    /** 登出：把当前 token 写入 Redis 黑名单，并删除登录态缓存。 */
    public void logout(String token) {
        if (token == null || token.isBlank()) {
            return;
        }
        if (!tokenProvider.validate(token)) {
            return;
        }
        long expireAt = tokenProvider.parseClaims(token).getExpiration().getTime();
        long remaining = Math.max(1, expireAt - System.currentTimeMillis());
        stringRedisTemplate.opsForValue().set(
                JwtAuthenticationFilter.BLACKLIST_PREFIX + token, "1", remaining, TimeUnit.MILLISECONDS);
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof SecurityUser user) {
            stringRedisTemplate.delete(loginKey(user.getUserId()));
        }
    }

    /** 当前登录用户。 */
    public SecurityUser currentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof SecurityUser user)) {
            throw BusinessException.of(ErrorCode.UNAUTHORIZED);
        }
        return user;
    }

    private LoginResponse issueTokens(SecurityUser user) {
        String access = tokenProvider.createToken(user);
        String refresh = tokenProvider.createRefreshToken(user);
        String userType = user.getRoles().stream()
                .map(AuthService::toUserTypeLabel)
                .distinct()
                .collect(Collectors.joining(","));
        LoginUser loginUser = LoginUser.of(user, access, tokenProvider.getExpirationMs(), userType);
        redisTemplate.opsForValue().set(loginKey(user.getUserId()), loginUser,
                Duration.ofMillis(tokenProvider.getExpirationMs()));
        return LoginResponse.builder()
                .accessToken(access)
                .refreshToken(refresh)
                .expiresIn(tokenProvider.getExpirationMs() / 1000)
                .userInfo(user)
                .build();
    }

    private String loginKey(Long userId) {
        return LOGIN_PREFIX + userId;
    }

    private static String toUserTypeLabel(String role) {
        return switch (role) {
            case "ADMIN" -> "管理员";
            case "CREATOR" -> "创作者";
            case "USER" -> "普通用户";
            default -> role;
        };
    }

    private SecurityUser buildSecurityUser(User user) {
        List<String> roles = Arrays.stream(user.getRole() == null ? new String[]{""} : user.getRole().split(","))
                .map(String::trim).filter(s -> !s.isEmpty()).toList();
        return SecurityUser.of(user.getId(), user.getUsername(), user.getPasswordHash(),
                user.getStatus(), roles, List.of());
    }
}

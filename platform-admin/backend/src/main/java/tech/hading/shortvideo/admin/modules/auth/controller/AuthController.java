package tech.hading.shortvideo.admin.modules.auth.controller;

import tech.hading.shortvideo.admin.common.Result;
import tech.hading.shortvideo.admin.modules.auth.dto.LoginRequest;
import tech.hading.shortvideo.admin.modules.auth.dto.LoginResponse;
import tech.hading.shortvideo.admin.modules.auth.dto.RefreshTokenRequest;
import tech.hading.shortvideo.admin.modules.auth.dto.RegisterRequest;
import tech.hading.shortvideo.admin.modules.auth.service.AuthService;
import tech.hading.shortvideo.admin.security.JwtAuthenticationFilter;
import tech.hading.shortvideo.admin.security.SecurityUser;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

/** 认证接口：登录、刷新、登出、获取当前用户。 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @Operation(summary = "普通用户/创作者登录（用户端）")
    @PostMapping("/user/login")
    public Result<LoginResponse> userLogin(@Valid @RequestBody LoginRequest request) {
        return Result.ok(authService.userLogin(request));
    }

    @Operation(summary = "管理员/创作者登录（管理端）")
    @PostMapping("/admin/login")
    public Result<LoginResponse> adminLogin(@Valid @RequestBody LoginRequest request) {
        return Result.ok(authService.adminLogin(request));
    }

    @Operation(summary = "普通用户注册")
    @PostMapping("/register")
    public Result<LoginResponse> register(@Valid @RequestBody RegisterRequest request) {
        return Result.ok(authService.register(request));
    }

    @Operation(summary = "刷新访问令牌")
    @PostMapping("/refresh")
    public Result<LoginResponse> refresh(@Valid @RequestBody RefreshTokenRequest request) {
        return Result.ok(authService.refresh(request));
    }

    @Operation(summary = "退出登录")
    @PostMapping("/logout")
    public Result<Void> logout(HttpServletRequest request) {
        String header = request.getHeader(JwtAuthenticationFilter.AUTH_HEADER);
        String token = StringUtils.hasText(header) && header.startsWith(JwtAuthenticationFilter.BEARER_PREFIX)
                ? header.substring(JwtAuthenticationFilter.BEARER_PREFIX.length())
                : header;
        authService.logout(token);
        return Result.ok();
    }

    @Operation(summary = "当前登录用户")
    @GetMapping("/me")
    public Result<SecurityUser> me() {
        return Result.ok(authService.currentUser());
    }
}

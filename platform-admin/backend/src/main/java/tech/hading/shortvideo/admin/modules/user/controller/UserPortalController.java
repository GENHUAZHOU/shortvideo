package tech.hading.shortvideo.admin.modules.user.controller;

import tech.hading.shortvideo.admin.common.Result;
import tech.hading.shortvideo.admin.modules.auth.service.AuthService;
import tech.hading.shortvideo.admin.modules.user.dto.PasswordChangeRequest;
import tech.hading.shortvideo.admin.modules.user.dto.ProfileUpdateRequest;
import tech.hading.shortvideo.admin.modules.user.dto.UserProfileVO;
import tech.hading.shortvideo.admin.modules.user.dto.UserVideoItemVO;
import tech.hading.shortvideo.admin.modules.user.service.UserPortalService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** 普通用户个人中心接口。 */
@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserPortalController {

    private final UserPortalService userPortalService;
    private final AuthService authService;

    @Operation(summary = "我的资料")
    @GetMapping("/profile")
    public Result<UserProfileVO> profile() {
        return Result.ok(userPortalService.profile(currentUserId()));
    }

    @Operation(summary = "修改资料")
    @PutMapping("/profile")
    public Result<Void> updateProfile(@Valid @RequestBody ProfileUpdateRequest request) {
        userPortalService.updateProfile(currentUserId(), request);
        return Result.ok();
    }

    @Operation(summary = "修改密码")
    @PutMapping("/password")
    public Result<Void> changePassword(@Valid @RequestBody PasswordChangeRequest request) {
        userPortalService.changePassword(currentUserId(), request);
        return Result.ok();
    }

    @Operation(summary = "注销账号")
    @DeleteMapping("/account")
    public Result<Void> closeAccount() {
        userPortalService.closeAccount(currentUserId());
        return Result.ok();
    }

    @Operation(summary = "播放历史")
    @GetMapping("/history")
    public Result<List<UserVideoItemVO>> history(
            @RequestParam(defaultValue = "30") int limit,
            @RequestParam(defaultValue = "0") int offset) {
        return Result.ok(userPortalService.history(currentUserId(), limit, offset));
    }

    @Operation(summary = "上报播放历史")
    @PostMapping("/history/{videoId}")
    public Result<Void> recordHistory(@PathVariable Long videoId) {
        userPortalService.recordHistory(currentUserId(), videoId);
        return Result.ok();
    }

    @Operation(summary = "清空播放历史")
    @DeleteMapping("/history")
    public Result<Void> clearHistory() {
        userPortalService.clearHistory(currentUserId());
        return Result.ok();
    }

    @Operation(summary = "我的点赞")
    @GetMapping("/likes")
    public Result<List<UserVideoItemVO>> likedVideos(
            @RequestParam(defaultValue = "30") int limit,
            @RequestParam(defaultValue = "0") int offset) {
        return Result.ok(userPortalService.likedVideos(currentUserId(), limit, offset));
    }

    @Operation(summary = "取消关注")
    @DeleteMapping("/following/{userId}")
    public Result<Void> unfollow(@PathVariable Long userId) {
        userPortalService.unfollow(currentUserId(), userId);
        return Result.ok();
    }

    private Long currentUserId() {
        return authService.currentUser().getUserId();
    }
}

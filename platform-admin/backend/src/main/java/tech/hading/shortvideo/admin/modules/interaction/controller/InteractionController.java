package tech.hading.shortvideo.admin.modules.interaction.controller;

import tech.hading.shortvideo.admin.common.Result;
import tech.hading.shortvideo.admin.modules.auth.service.AuthService;
import tech.hading.shortvideo.admin.modules.interaction.service.InteractionService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/** 点赞、收藏、关注接口。 */
@RestController
@RequestMapping("/api/interactions")
@RequiredArgsConstructor
public class InteractionController {

    private final InteractionService interactionService;
    private final AuthService authService;

    @Operation(summary = "点赞/取消点赞")
    @PutMapping("/like/{videoId}")
    public Result<Boolean> like(@PathVariable Long videoId) {
        return Result.ok(interactionService.toggleLike(videoId, authService.currentUser().getUserId()));
    }

    @Operation(summary = "收藏/取消收藏")
    @PutMapping("/favorite/{videoId}")
    public Result<Boolean> favorite(@PathVariable Long videoId) {
        return Result.ok(interactionService.toggleFavorite(videoId, authService.currentUser().getUserId()));
    }

    @Operation(summary = "关注/取消关注")
    @PutMapping("/follow/{userId}")
    public Result<Boolean> follow(@PathVariable Long userId) {
        return Result.ok(interactionService.toggleFollow(userId, authService.currentUser().getUserId()));
    }

    @Operation(summary = "互动计数")
    @GetMapping("/counts/{videoId}")
    public Result<Map<String, Object>> counts(@PathVariable Long videoId) {
        return Result.ok(interactionService.counts(videoId));
    }

    @Operation(summary = "当前用户互动状态")
    @GetMapping("/status/{videoId}")
    public Result<Map<String, Object>> status(@PathVariable Long videoId) {
        return Result.ok(interactionService.status(videoId, authService.currentUser().getUserId()));
    }

    @Operation(summary = "粉丝列表")
    @GetMapping("/followers")
    public Result<java.util.List<Map<String, Object>>> followers() {
        return Result.ok(interactionService.followers(authService.currentUser().getUserId()));
    }

    @Operation(summary = "关注列表")
    @GetMapping("/following")
    public Result<java.util.List<Map<String, Object>>> following() {
        return Result.ok(interactionService.following(authService.currentUser().getUserId()));
    }
}

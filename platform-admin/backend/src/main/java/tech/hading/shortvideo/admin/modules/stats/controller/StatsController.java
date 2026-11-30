package tech.hading.shortvideo.admin.modules.stats.controller;

import tech.hading.shortvideo.admin.common.Result;
import tech.hading.shortvideo.admin.modules.auth.service.AuthService;
import tech.hading.shortvideo.admin.modules.stats.service.StatsService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/** 数据统计接口。 */
@RestController
@RequiredArgsConstructor
public class StatsController {

    private final StatsService statsService;
    private final AuthService authService;

    @Operation(summary = "平台总览")
    @GetMapping("/api/admin/stats/overview")
    public Result<Map<String, Object>> adminOverview() {
        return Result.ok(statsService.adminOverview());
    }

    @Operation(summary = "发布趋势")
    @GetMapping("/api/admin/stats/trend")
    public Result<List<Map<String, Object>>> adminTrend(@RequestParam(defaultValue = "7") int days) {
        return Result.ok(statsService.publishTrend(days, null));
    }

    @Operation(summary = "播放 Top10")
    @GetMapping("/api/admin/stats/top-videos")
    public Result<List<Map<String, Object>>> topVideos(@RequestParam(defaultValue = "10") int limit) {
        return Result.ok(statsService.topVideos(limit));
    }

    @Operation(summary = "分类分布")
    @GetMapping("/api/admin/stats/categories")
    public Result<List<Map<String, Object>>> categoryDistribution() {
        return Result.ok(statsService.categoryDistribution());
    }

    @Operation(summary = "创作者总览")
    @GetMapping("/api/creator/stats/overview")
    public Result<Map<String, Object>> creatorOverview() {
        return Result.ok(statsService.creatorOverview(authService.currentUser().getUserId()));
    }

    @Operation(summary = "创作者发布趋势")
    @GetMapping("/api/creator/stats/trend")
    public Result<List<Map<String, Object>>> creatorTrend(@RequestParam(defaultValue = "7") int days) {
        return Result.ok(statsService.publishTrend(days, authService.currentUser().getUserId()));
    }
}

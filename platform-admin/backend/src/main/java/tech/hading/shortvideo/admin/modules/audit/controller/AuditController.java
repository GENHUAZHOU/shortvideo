package tech.hading.shortvideo.admin.modules.audit.controller;

import tech.hading.shortvideo.admin.common.Result;
import tech.hading.shortvideo.admin.modules.audit.entity.Audit;
import tech.hading.shortvideo.admin.modules.audit.service.AuditService;
import tech.hading.shortvideo.admin.modules.auth.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/** 内容审核接口（平台管理端）。 */
@RestController
@RequestMapping("/api/admin/audits")
@RequiredArgsConstructor
public class AuditController {

    private final AuditService auditService;
    private final AuthService authService;

    @Operation(summary = "待审核视频列表")
    @GetMapping("/pending")
    public Result<List<Map<String, Object>>> pending(@RequestParam(defaultValue = "20") int limit,
                                                     @RequestParam(defaultValue = "0") int offset) {
        return Result.ok(auditService.pendingVideos(limit, offset));
    }

    @Operation(summary = "审核视频")
    @PutMapping("/{videoId}/review")
    public Result<Void> review(@PathVariable Long videoId,
                               @RequestParam boolean passed,
                               @RequestParam(required = false) String reason) {
        auditService.review(videoId, passed, reason, authService.currentUser());
        return Result.ok();
    }

    @Operation(summary = "审核历史")
    @GetMapping("/history")
    public Result<List<Audit>> history(@RequestParam(defaultValue = "20") int limit,
                                       @RequestParam(defaultValue = "0") int offset) {
        return Result.ok(auditService.history(limit, offset));
    }

    @Operation(summary = "待审数量")
    @GetMapping("/pending-count")
    public Result<Long> pendingCount() {
        return Result.ok(auditService.pendingCount());
    }
}

package tech.hading.shortvideo.admin.modules.system.controller;

import tech.hading.shortvideo.admin.common.Result;
import tech.hading.shortvideo.admin.modules.system.entity.SystemConfig;
import tech.hading.shortvideo.admin.modules.system.service.SystemService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** 系统配置接口（平台管理端）。 */
@RestController
@RequestMapping("/api/admin/configs")
@RequiredArgsConstructor
public class SystemController {

    private final SystemService systemService;

    @Operation(summary = "配置列表")
    @GetMapping
    public Result<List<SystemConfig>> list() {
        return Result.ok(systemService.list());
    }

    @Operation(summary = "保存配置")
    @PutMapping
    public Result<Void> save(@RequestParam String key,
                             @RequestParam String value,
                             @RequestParam(required = false) String remark) {
        systemService.save(key, value, remark);
        return Result.ok();
    }

    @Operation(summary = "删除配置")
    @DeleteMapping("/{key}")
    public Result<Void> delete(@PathVariable String key) {
        systemService.delete(key);
        return Result.ok();
    }
}

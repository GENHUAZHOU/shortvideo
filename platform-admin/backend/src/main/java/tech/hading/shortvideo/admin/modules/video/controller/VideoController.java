package tech.hading.shortvideo.admin.modules.video.controller;

import tech.hading.shortvideo.admin.common.FeedPage;
import tech.hading.shortvideo.admin.common.PageResult;
import tech.hading.shortvideo.admin.common.Result;
import tech.hading.shortvideo.admin.modules.auth.service.AuthService;
import tech.hading.shortvideo.admin.modules.video.entity.Video;
import tech.hading.shortvideo.admin.modules.video.service.VideoService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/** 视频接口：创作者上传/发布与平台审核管理共用。 */
@RestController
@RequiredArgsConstructor
public class VideoController {

    private final VideoService videoService;
    private final AuthService authService;

    @Operation(summary = "创作者上传视频")
    @PostMapping("/api/creator/videos/upload")
    public Result<Long> upload(@RequestParam("file") MultipartFile file,
                               @RequestParam(required = false) String title,
                               @RequestParam(required = false) String description,
                               @RequestParam(required = false) Long categoryId) {
        return Result.ok(videoService.upload(file, title, description, categoryId, authService.currentUser()));
    }

    @Operation(summary = "创作者提交发布")
    @PutMapping("/api/creator/videos/{id}/publish")
    public Result<Void> publish(@PathVariable Long id) {
        videoService.publish(id, authService.currentUser());
        return Result.ok();
    }

    @Operation(summary = "创作者视频列表")
    @GetMapping("/api/creator/videos")
    public Result<PageResult<Video>> creatorList(@RequestParam(defaultValue = "1") long current,
                                                 @RequestParam(defaultValue = "10") long size,
                                                 @RequestParam(required = false) Integer status) {
        return Result.ok(videoService.pageForCreator(current, size, status, authService.currentUser()));
    }

    @Operation(summary = "创作者删除视频")
    @DeleteMapping("/api/creator/videos/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        videoService.removeVideo(id, authService.currentUser());
        return Result.ok();
    }

    @Operation(summary = "平台视频列表")
    @GetMapping("/api/admin/videos")
    public Result<PageResult<Video>> adminList(@RequestParam(defaultValue = "1") long current,
                                               @RequestParam(defaultValue = "10") long size,
                                               @RequestParam(required = false) Integer status,
                                               @RequestParam(required = false) String keyword) {
        return Result.ok(videoService.pageForAdmin(current, size, status, keyword));
    }

    @Operation(summary = "平台下架视频")
    @PutMapping("/api/admin/videos/{id}/offline")
    public Result<Void> offline(@PathVariable Long id) {
        videoService.takeDown(id);
        return Result.ok();
    }

    @Operation(summary = "视频详情")
    @GetMapping("/api/videos/{id}")
    public Result<Video> detail(@PathVariable Long id) {
        return Result.ok(videoService.detail(id));
    }

    @Operation(summary = "推荐流")
    @GetMapping("/api/videos/recommend")
    public Result<FeedPage<Video>> recommend(@RequestParam(required = false) Long categoryId,
                                             @RequestParam(defaultValue = "1") int page,
                                             @RequestParam(defaultValue = "10") int size) {
        return Result.ok(videoService.recommend(categoryId, page, size));
    }

    @Operation(summary = "首页信息流（分页）")
    @GetMapping("/api/videos/feed")
    public Result<FeedPage<Video>> feed(@RequestParam(required = false) Long categoryId,
                                        @RequestParam(defaultValue = "1") int page,
                                        @RequestParam(defaultValue = "10") int size) {
        return Result.ok(videoService.recommend(categoryId, page, size));
    }
}

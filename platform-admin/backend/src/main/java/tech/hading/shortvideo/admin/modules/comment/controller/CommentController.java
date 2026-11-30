package tech.hading.shortvideo.admin.modules.comment.controller;

import tech.hading.shortvideo.admin.common.Result;
import tech.hading.shortvideo.admin.modules.auth.service.AuthService;
import tech.hading.shortvideo.admin.modules.comment.entity.Comment;
import tech.hading.shortvideo.admin.modules.comment.service.CommentService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** 评论接口。 */
@RestController
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;
    private final AuthService authService;

    @Operation(summary = "视频评论列表")
    @GetMapping("/api/comments")
    public Result<List<Comment>> list(@RequestParam Long videoId,
                                      @RequestParam(defaultValue = "20") int limit,
                                      @RequestParam(defaultValue = "0") int offset) {
        return Result.ok(commentService.listByVideo(videoId, limit, offset));
    }

    @Operation(summary = "发表评论")
    @PostMapping("/api/comments")
    public Result<Long> add(@RequestParam Long videoId,
                            @RequestParam String content,
                            @RequestParam(required = false) Long parentId) {
        return Result.ok(commentService.add(videoId, authService.currentUser(), content, parentId));
    }

    @Operation(summary = "创作者评论列表")
    @GetMapping("/api/creator/comments")
    public Result<List<Comment>> creatorList(@RequestParam(defaultValue = "100") int limit,
                                             @RequestParam(defaultValue = "0") int offset) {
        return Result.ok(commentService.listByCreator(authService.currentUser().getUserId(), limit, offset));
    }

    @Operation(summary = "管理端评论检索")
    @GetMapping("/api/admin/comments")
    public Result<List<Comment>> search(@RequestParam(required = false) String keyword,
                                        @RequestParam(required = false) Integer status,
                                        @RequestParam(defaultValue = "20") int limit,
                                        @RequestParam(defaultValue = "0") int offset) {
        return Result.ok(commentService.search(keyword, status, limit, offset));
    }

    @Operation(summary = "隐藏评论")
    @PutMapping("/api/admin/comments/{id}/hide")
    public Result<Void> hide(@PathVariable Long id) {
        commentService.hide(id);
        return Result.ok();
    }

    @Operation(summary = "删除评论")
    @DeleteMapping("/api/admin/comments/{id}")
    public Result<Void> remove(@PathVariable Long id) {
        commentService.remove(id);
        return Result.ok();
    }
}

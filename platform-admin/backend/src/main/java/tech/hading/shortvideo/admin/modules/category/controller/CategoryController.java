package tech.hading.shortvideo.admin.modules.category.controller;

import tech.hading.shortvideo.admin.common.Result;
import tech.hading.shortvideo.admin.modules.category.entity.Category;
import tech.hading.shortvideo.admin.modules.category.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** 分类管理接口。 */
@RestController
@RequestMapping("/api/admin/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    @Operation(summary = "分类树")
    @GetMapping("/tree")
    public Result<List<Category>> tree() {
        return Result.ok(categoryService.tree());
    }

    @Operation(summary = "分类列表")
    @GetMapping
    public Result<List<Category>> list() {
        return Result.ok(categoryService.listAll());
    }

    @Operation(summary = "新增分类")
    @PostMapping
    public Result<Long> create(@RequestBody Category category) {
        return Result.ok(categoryService.create(category));
    }

    @Operation(summary = "编辑分类")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody Category category) {
        category.setId(id);
        categoryService.update(category);
        return Result.ok();
    }

    @Operation(summary = "删除分类")
    @DeleteMapping("/{id}")
    public Result<Void> remove(@PathVariable Long id) {
        categoryService.remove(id);
        return Result.ok();
    }
}

package tech.hading.shortvideo.admin.modules.category.controller;

import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tech.hading.shortvideo.admin.common.Result;
import tech.hading.shortvideo.admin.modules.category.entity.Category;
import tech.hading.shortvideo.admin.modules.category.service.CategoryService;

import java.util.List;

/** 面向移动端的公开分类接口：首页动态 Tab 数据源，无需登录。 */
@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryPublicController {

    private final CategoryService categoryService;

    @Operation(summary = "启用的一级分类列表（首页动态 Tab）")
    @GetMapping
    public Result<List<Category>> firstLevel() {
        return Result.ok(categoryService.listFirstLevel());
    }
}

package com.lsu.accounting.controller;

import com.lsu.accounting.common.AuthInterceptor;
import com.lsu.accounting.common.Result;
import com.lsu.accounting.entity.Category;
import com.lsu.accounting.enums.RecordType;
import com.lsu.accounting.service.CategoryService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 收支类型管理控制器（收入类型：工资、奖金等；支出类型：吃饭、日常用品、小吃等）
 */
@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    public record CategoryRequest(
            @NotBlank(message = "分类名称不能为空") String name,
            @NotNull(message = "收支类型不能为空") RecordType type) {}

    /** 添加收支类型 */
    @PostMapping
    public Result<Category> create(@RequestAttribute(AuthInterceptor.ATTR_USER_ID) Long userId,
                                   @Valid @RequestBody CategoryRequest req) {
        return Result.ok(categoryService.create(userId, req.name(), req.type()));
    }

    /** 修改收支类型 */
    @PutMapping("/{id}")
    public Result<Category> update(@RequestAttribute(AuthInterceptor.ATTR_USER_ID) Long userId,
                                   @PathVariable Long id,
                                   @Valid @RequestBody CategoryRequest req) {
        return Result.ok(categoryService.update(userId, id, req.name(), req.type()));
    }

    /** 删除收支类型 */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@RequestAttribute(AuthInterceptor.ATTR_USER_ID) Long userId,
                               @PathVariable Long id) {
        categoryService.delete(userId, id);
        return Result.ok();
    }

    /** 查询个人收支类型列表 */
    @GetMapping
    public Result<List<Category>> list(@RequestAttribute(AuthInterceptor.ATTR_USER_ID) Long userId,
                                       @RequestParam(required = false) RecordType type) {
        return Result.ok(categoryService.list(userId, type));
    }
}

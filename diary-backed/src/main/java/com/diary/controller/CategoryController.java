package com.diary.controller;

import com.diary.entity.Category;
import com.diary.entity.Result;
import com.diary.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/category")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    // 2.1 文章分类列表
    @GetMapping
    public Result<List<Category>> categoryList() {
        List<Category> list = categoryService.listByUser();
        return Result.success(list);
    }

    // 2.2 新增文章分类
    @PostMapping
    public Result<?> addCategory(@RequestBody @Validated Category category) {
        categoryService.addCategory(category);
        return Result.success();
    }

    // 2.3 更新文章分类
    @PutMapping
    public Result<?> updateCategory(@RequestBody @Validated(Category.Update.class) Category category) {
        categoryService.updateCategory(category);
        return Result.success();
    }

    // 2.4 获取文章分类详情
    @GetMapping("/detail")
    public Result<Category> categoryDetail(@RequestParam Integer id) {
        Category category = categoryService.findById(id);
        if (category == null) {
            return Result.error("分类不存在");
        }
        return Result.success(category);
    }

    // 2.5 删除文章分类
    @DeleteMapping
    public Result<?> deleteCategory(@RequestParam Integer id) {
        categoryService.deleteById(id);
        return Result.success();
    }
}
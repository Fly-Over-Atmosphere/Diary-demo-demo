package com.diary.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.diary.entity.Category;

import java.util.List;

public interface CategoryService extends IService<Category> {
    // 查询当前用户所有分类
    List<Category> listByUser();

    // 新增分类
    void addCategory(Category category);

    // 更新分类
    void updateCategory(Category category);

    // 根据id查询分类详情
    Category findById(Integer id);

    // 删除分类
    void deleteById(Integer id);
}
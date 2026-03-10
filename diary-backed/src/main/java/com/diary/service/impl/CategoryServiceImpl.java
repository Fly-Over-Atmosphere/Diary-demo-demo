package com.diary.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.diary.entity.Category;
import com.diary.mapper.CategoryMapper;
import com.diary.service.CategoryService;
import com.diary.utils.ThreadLocalUtil;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryServiceImpl extends ServiceImpl<CategoryMapper, Category> implements CategoryService {

    @Override
    public List<Category> listByUser() {
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Category::getCreateUser, ThreadLocalUtil.getUserId());
        return this.list(wrapper);
    }

    @Override
    public void addCategory(Category category) {
        category.setCreateUser(ThreadLocalUtil.getUserId());
        this.save(category);
    }

    @Override
    public void updateCategory(Category category) {
        // 校验分类归属当前用户
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Category::getId, category.getId())
                .eq(Category::getCreateUser, ThreadLocalUtil.getUserId());
        Category existCategory = this.getOne(wrapper);
        if (existCategory == null) {
            throw new RuntimeException("无权限操作该分类");
        }
        this.updateById(category);
    }

    @Override
    public Category findById(Integer id) {
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Category::getId, id)
                .eq(Category::getCreateUser, ThreadLocalUtil.getUserId());
        return this.getOne(wrapper);
    }

    @Override
    public void deleteById(Integer id) {
        // 校验分类归属
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Category::getId, id)
                .eq(Category::getCreateUser, ThreadLocalUtil.getUserId());
        Category existCategory = this.getOne(wrapper);
        if (existCategory == null) {
            throw new RuntimeException("无权限操作该分类");
        }
        this.removeById(id);
    }
}
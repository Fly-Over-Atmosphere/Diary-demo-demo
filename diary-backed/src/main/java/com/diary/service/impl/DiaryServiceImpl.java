package com.diary.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.diary.entity.Diary;
import com.diary.entity.PageBean;
import com.diary.mapper.DiaryMapper;
import com.diary.service.DiaryService;
import com.diary.utils.ThreadLocalUtil;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class DiaryServiceImpl extends ServiceImpl<DiaryMapper, Diary> implements DiaryService {

    @Override
    public PageBean<Diary> listByPage(Integer pageNum, Integer pageSize, Integer categoryId, String state) {
        // 分页对象
        Page<Diary> page = new Page<>(pageNum, pageSize);
        // 查询条件
        LambdaQueryWrapper<Diary> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Diary::getCreateUser, ThreadLocalUtil.getUserId());
        wrapper.eq(categoryId != null, Diary::getCategoryId, categoryId);
        wrapper.eq(StringUtils.hasText(state), Diary::getState, state);
        // 执行分页查询
        Page<Diary> resultPage = this.page(page, wrapper);
        // 封装返回
        return new PageBean<>(resultPage.getTotal(), resultPage.getRecords());
    }

    @Override
    public void addDiary(Diary diary) {
        diary.setCreateUser(ThreadLocalUtil.getUserId());
        this.save(diary);
    }

    @Override
    public void updateDiary(Diary diary) {
        // 校验文章归属当前用户
        LambdaQueryWrapper<Diary> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Diary::getId, diary.getId())
                .eq(Diary::getCreateUser, ThreadLocalUtil.getUserId());
        Diary existDiary = this.getOne(wrapper);
        if (existDiary == null) {
            throw new RuntimeException("无权限操作该文章");
        }
        this.updateById(diary);
    }

    @Override
    public Diary findById(Integer id) {
        LambdaQueryWrapper<Diary> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Diary::getId, id)
                .eq(Diary::getCreateUser, ThreadLocalUtil.getUserId());
        return this.getOne(wrapper);
    }

    @Override
    public void deleteById(Integer id) {
        // 校验文章归属
        LambdaQueryWrapper<Diary> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Diary::getId, id)
                .eq(Diary::getCreateUser, ThreadLocalUtil.getUserId());
        Diary existDiary = this.getOne(wrapper);
        if (existDiary == null) {
            throw new RuntimeException("无权限操作该文章");
        }
        this.removeById(id);
    }
}
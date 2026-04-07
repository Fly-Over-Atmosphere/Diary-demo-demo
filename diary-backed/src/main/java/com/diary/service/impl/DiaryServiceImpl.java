package com.diary.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.diary.entity.Diary;
import com.diary.entity.PageBean;
import com.diary.mapper.DiaryMapper;
import com.diary.service.DiaryService;
import com.diary.utils.ThreadLocalUtil;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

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
        // 只查询未删除的日记
        wrapper.eq(Diary::getIsDeleted, 0).or().isNull(Diary::getIsDeleted);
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
        // 软删除：更新删除标记和删除时间
        LambdaUpdateWrapper<Diary> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Diary::getId, id)
                .set(Diary::getIsDeleted, 1)
                .set(Diary::getDeleteTime, LocalDateTime.now());
        this.update(updateWrapper);
    }

    @Override
    public PageBean<Diary> listDeletedByPage(Integer pageNum, Integer pageSize) {
        // 分页对象
        Page<Diary> page = new Page<>(pageNum, pageSize);
        // 查询条件：已删除的日记
        LambdaQueryWrapper<Diary> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Diary::getCreateUser, ThreadLocalUtil.getUserId());
        wrapper.eq(Diary::getIsDeleted, 1);
        wrapper.orderByDesc(Diary::getDeleteTime);
        // 执行分页查询
        Page<Diary> resultPage = this.page(page, wrapper);
        // 封装返回
        return new PageBean<>(resultPage.getTotal(), resultPage.getRecords());
    }

    @Override
    public void restoreDiary(Integer id) {
        // 校验文章归属
        LambdaQueryWrapper<Diary> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Diary::getId, id)
                .eq(Diary::getCreateUser, ThreadLocalUtil.getUserId())
                .eq(Diary::getIsDeleted, 1);
        Diary existDiary = this.getOne(wrapper);
        if (existDiary == null) {
            throw new RuntimeException("无权限操作该文章或文章不在回收站中");
        }
        // 恢复：清除删除标记和删除时间
        LambdaUpdateWrapper<Diary> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Diary::getId, id)
                .set(Diary::getIsDeleted, 0)
                .set(Diary::getDeleteTime, null);
        this.update(updateWrapper);
    }

    @Override
    public void permanentlyDeleteById(Integer id) {
        // 校验文章归属
        LambdaQueryWrapper<Diary> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Diary::getId, id)
                .eq(Diary::getCreateUser, ThreadLocalUtil.getUserId())
                .eq(Diary::getIsDeleted, 1);
        Diary existDiary = this.getOne(wrapper);
        if (existDiary == null) {
            throw new RuntimeException("无权限操作该文章或文章不在回收站中");
        }
        // 永久删除
        this.removeById(id);
    }
}
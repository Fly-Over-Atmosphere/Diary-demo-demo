package com.diary.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.diary.entity.Diary;
import com.diary.entity.PageBean;

public interface DiaryService extends IService<Diary> {
    // 条件分页查询文章列表（未删除的）
    PageBean<Diary> listByPage(Integer pageNum, Integer pageSize, Integer categoryId, String state);

    // 新增文章
    void addDiary(Diary diary);

    // 更新文章
    void updateDiary(Diary diary);

    // 根据id查询文章详情
    Diary findById(Integer id);

    // 软删除文章
    void deleteById(Integer id);

    // 查询回收站列表
    PageBean<Diary> listDeletedByPage(Integer pageNum, Integer pageSize);

    // 恢复已删除的文章
    void restoreDiary(Integer id);

    // 永久删除文章
    void permanentlyDeleteById(Integer id);
}
package com.diary.controller;

import com.diary.entity.Diary;
import com.diary.entity.PageBean;
import com.diary.entity.Result;
import com.diary.service.DiaryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/article")
public class DiaryController {

    @Autowired
    private DiaryService diaryService;

    // 3.1 发布文章（新增）
    @PostMapping
    public Result<?> addArticle(@RequestBody @Validated Diary diary) {
        diaryService.addDiary(diary);
        return Result.success();
    }

    // 3.2 更新文章
    @PutMapping
    public Result<?> updateArticle(@RequestBody @Validated(Diary.Update.class) Diary diary) {
        diaryService.updateDiary(diary);
        return Result.success();
    }

    // 3.3 获取文章详情
    @GetMapping("/detail")
    public Result<Diary> articleDetail(@RequestParam Integer id) {
        Diary diary = diaryService.findById(id);
        if (diary == null) {
            return Result.error("文章不存在");
        }
        return Result.success(diary);
    }

    // 3.4 删除文章
    @DeleteMapping
    public Result<?> deleteArticle(@RequestParam Integer id) {
        diaryService.deleteById(id);
        return Result.success();
    }

    // 3.5 文章列表(条件分页)
    @GetMapping
    public Result<PageBean<Diary>> articleList(
            @RequestParam Integer pageNum,
            @RequestParam Integer pageSize,
            @RequestParam(required = false) Integer categoryId,
            @RequestParam(required = false) String state
    ) {
        PageBean<Diary> pageBean = diaryService.listByPage(pageNum, pageSize, categoryId, state);
        return Result.success(pageBean);
    }

    // 3.6 回收站列表
    @GetMapping("/recycle")
    public Result<PageBean<Diary>> recycleBinList(
            @RequestParam Integer pageNum,
            @RequestParam Integer pageSize
    ) {
        PageBean<Diary> pageBean = diaryService.listDeletedByPage(pageNum, pageSize);
        return Result.success(pageBean);
    }

    // 3.7 恢复日记
    @PutMapping("/restore")
    public Result<?> restoreArticle(@RequestParam Integer id) {
        diaryService.restoreDiary(id);
        return Result.success();
    }

    // 3.8 永久删除日记
    @DeleteMapping("/permanent")
    public Result<?> permanentlyDeleteArticle(@RequestParam Integer id) {
        diaryService.permanentlyDeleteById(id);
        return Result.success();
    }
}
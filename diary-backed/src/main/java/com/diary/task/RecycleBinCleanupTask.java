package com.diary.task;

import com.diary.mapper.DiaryMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * 回收站清理定时任务
 * 每天凌晨2点执行，清理超过30天的已删除日记
 */
@Component
public class RecycleBinCleanupTask {

    private static final Logger log = LoggerFactory.getLogger(RecycleBinCleanupTask.class);

    @Autowired
    private DiaryMapper diaryMapper;

    /**
     * 每天凌晨2点执行清理任务
     * cron表达式：秒 分 时 日 月 周
     */
    @Scheduled(cron = "0 0 2 * * ?")
    public void cleanupRecycleBin() {
        log.info("开始执行回收站清理任务...");
        
        // 计算30天前的时间
        LocalDateTime thirtyDaysAgo = LocalDateTime.now().minusDays(30);
        
        try {
            // 删除超过30天的已删除日记
            int deletedCount = diaryMapper.deleteBefore(thirtyDaysAgo);
            log.info("回收站清理完成，共清理 {} 条日记", deletedCount);
        } catch (Exception e) {
            log.error("回收站清理任务执行失败", e);
        }
    }
}

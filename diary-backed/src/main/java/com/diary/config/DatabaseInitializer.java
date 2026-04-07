package com.diary.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * 数据库初始化器
 * 应用启动时自动检查并添加缺失的数据库列
 */
@Component
public class DatabaseInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DatabaseInitializer.class);

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public void run(String... args) {
        log.info("开始检查数据库表结构...");
        
        try {
            // 检查并添加 weather 列
            if (!columnExists("diary", "weather")) {
                log.info("添加 weather 列...");
                jdbcTemplate.execute("ALTER TABLE diary ADD COLUMN weather VARCHAR(20) COMMENT '天气' AFTER category_id");
                log.info("weather 列添加成功");
            }
            
            // 检查并添加 mood 列
            if (!columnExists("diary", "mood")) {
                log.info("添加 mood 列...");
                jdbcTemplate.execute("ALTER TABLE diary ADD COLUMN mood VARCHAR(20) COMMENT '心情' AFTER weather");
                log.info("mood 列添加成功");
            }
            
            // 检查并添加 is_deleted 列
            if (!columnExists("diary", "is_deleted")) {
                log.info("添加 is_deleted 列...");
                jdbcTemplate.execute("ALTER TABLE diary ADD COLUMN is_deleted INT DEFAULT 0 COMMENT '软删除标记：0-未删除，1-已删除' AFTER update_time");
                log.info("is_deleted 列添加成功");
            }
            
            // 检查并添加 delete_time 列
            if (!columnExists("diary", "delete_time")) {
                log.info("添加 delete_time 列...");
                jdbcTemplate.execute("ALTER TABLE diary ADD COLUMN delete_time DATETIME COMMENT '删除时间' AFTER is_deleted");
                log.info("delete_time 列添加成功");
            }
            
            log.info("数据库表结构检查完成");
        } catch (Exception e) {
            log.error("数据库初始化失败", e);
        }
    }
    
    /**
     * 检查列是否存在
     */
    private boolean columnExists(String tableName, String columnName) {
        try {
            String sql = "SELECT COLUMN_NAME FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = ? AND COLUMN_NAME = ?";
            List<Map<String, Object>> result = jdbcTemplate.queryForList(sql, tableName, columnName);
            return !result.isEmpty();
        } catch (Exception e) {
            log.error("检查列是否存在时出错", e);
            return false;
        }
    }
}

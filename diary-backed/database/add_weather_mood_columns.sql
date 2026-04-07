-- 添加 weather 和 mood 列到 diary 表
-- 执行此脚本前，请确保已经连接到正确的数据库

USE diary;

-- 添加 weather 列（如果不存在）
ALTER TABLE diary
ADD COLUMN IF NOT EXISTS weather VARCHAR(20) COMMENT '天气' AFTER category_id;

-- 添加 mood 列（如果不存在）
ALTER TABLE diary
ADD COLUMN IF NOT EXISTS mood VARCHAR(20) COMMENT '心情' AFTER weather;

-- 添加 is_deleted 列（回收站功能，如果不存在）
ALTER TABLE diary
ADD COLUMN IF NOT EXISTS is_deleted INT DEFAULT 0 COMMENT '软删除标记：0-未删除，1-已删除' AFTER update_time;

-- 添加 delete_time 列（回收站功能，如果不存在）
ALTER TABLE diary
ADD COLUMN IF NOT EXISTS delete_time DATETIME COMMENT '删除时间' AFTER is_deleted;

-- 查看表结构确认修改
DESCRIBE diary;

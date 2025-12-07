-- 为 sys_user 表添加 student_no 字段
-- 如果字段已存在，请忽略此 SQL

-- 检查并添加 student_no 字段
ALTER TABLE sys_user 
ADD COLUMN IF NOT EXISTS student_no VARCHAR(30) UNIQUE COMMENT '学号' 
AFTER mobile;

-- 或者使用以下语句（适用于不支持 IF NOT EXISTS 的 MySQL 版本）
-- ALTER TABLE sys_user ADD COLUMN student_no VARCHAR(30) UNIQUE COMMENT '学号' AFTER mobile;

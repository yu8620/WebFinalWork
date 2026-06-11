-- ============================================
-- 删除帖子时外键约束处理
-- ============================================

USE bbs_db;

-- 方案一：修改外键约束，添加 ON DELETE CASCADE（推荐，但需谨慎）
-- 注意：执行前请备份数据！

-- 1. 删除 browse_histories 的外键约束
ALTER TABLE browse_histories 
DROP FOREIGN KEY browse_histories_ibfk_2;

-- 2. 重新添加外键约束，添加 ON DELETE CASCADE
ALTER TABLE browse_histories 
ADD CONSTRAINT browse_histories_ibfk_2 
FOREIGN KEY (post_id) REFERENCES posts(id) 
ON DELETE CASCADE;

-- 3. 删除 replies 的外键约束（如果存在）
-- 先查看 replies 表的外键
SELECT 
    CONSTRAINT_NAME,
    TABLE_NAME,
    COLUMN_NAME,
    REFERENCED_TABLE_NAME,
    REFERENCED_COLUMN_NAME
FROM
    INFORMATION_SCHEMA.KEY_COLUMN_USAGE
WHERE
    REFERENCED_TABLE_NAME = 'posts' 
    AND TABLE_SCHEMA = 'bbs_db';

-- 如果 replies 表有外键约束，也需要添加 ON DELETE CASCADE
-- ALTER TABLE replies 
-- DROP FOREIGN KEY replies_ibfk_1;  -- 注意：约束名可能不同
-- 
-- ALTER TABLE replies 
-- ADD CONSTRAINT replies_ibfk_1 
-- FOREIGN KEY (post_id) REFERENCES posts(id) 
-- ON DELETE CASCADE;

-- ============================================
-- 方案二：在代码中手动删除（当前采用的方式）
-- 见 PostController.deletePost() 方法
-- ============================================

SELECT '✅ 外键约束处理脚本已准备' AS message;
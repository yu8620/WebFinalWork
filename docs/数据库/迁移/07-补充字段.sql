-- ============================================
-- 补充项目中新增但数据库中缺失的字段
-- ============================================

USE bbs_db;

-- 1. 为 users 表添加 avatar 和 nickname 字段（用户主页功能）
ALTER TABLE users 
ADD COLUMN avatar VARCHAR(255) COMMENT '头像路径' AFTER contact_info;

ALTER TABLE users 
ADD COLUMN nickname VARCHAR(50) COMMENT '昵称' AFTER avatar;

-- 2. 为 posts 表添加 tags 字段（帖子标签系统）
-- 注意：如果之前已经执行过 06-添加帖子标签字段.sql，则此步骤可跳过
ALTER TABLE posts 
ADD COLUMN tags VARCHAR(200) COMMENT '帖子标签（逗号分隔，如：求助,分享,讨论）' 
AFTER view_count;

-- 3. 验证所有表结构
SELECT '=== users 表结构 ===' AS info;
DESC users;

SELECT '=== posts 表结构 ===' AS info;
DESC posts;

SELECT '=== browse_histories 表是否存在 ===' AS info;
SHOW TABLES LIKE 'browse_histories';

SELECT '✅ 字段补充完成！' AS message;
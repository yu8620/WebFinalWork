-- ============================================
-- 为 posts 表添加 tags 字段（帖子标签系统）
-- ============================================

USE bbs_db;

-- 添加 tags 字段
ALTER TABLE posts 
ADD COLUMN tags VARCHAR(200) COMMENT '帖子标签（逗号分隔，如：求助,分享,讨论）' 
AFTER view_count;

-- 验证字段是否添加成功
DESC posts;
-- 回复点赞功能（增量迁移）
-- 全新部署请使用 docs/数据库/完整建表-最新版.sql

USE bbs_db;

SET @sql := IF(
    (SELECT COUNT(*) FROM information_schema.COLUMNS
     WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'replies' AND COLUMN_NAME = 'like_count') = 0,
    'ALTER TABLE replies ADD COLUMN like_count INT NOT NULL DEFAULT 0 COMMENT ''回复点赞数'' AFTER adopted_points',
    'SELECT ''replies.like_count already exists''');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

CREATE TABLE IF NOT EXISTS reply_likes (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    reply_id BIGINT NOT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_user_reply (user_id, reply_id),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (reply_id) REFERENCES replies(id) ON DELETE CASCADE
);

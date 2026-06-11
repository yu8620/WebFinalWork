-- 求助帖悬赏采纳功能（增量迁移，采纳按钮报错时务必执行本脚本）
-- 全新部署请使用 docs/数据库/完整建表-最新版.sql

USE bbs_db;

-- posts.bounty_claimed
SET @sql := IF(
    (SELECT COUNT(*) FROM information_schema.COLUMNS
     WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'posts' AND COLUMN_NAME = 'bounty_claimed') = 0,
    'ALTER TABLE posts ADD COLUMN bounty_claimed TINYINT NOT NULL DEFAULT 0 COMMENT ''0悬赏未发放 1已采纳发放'' AFTER reward_points',
    'SELECT ''posts.bounty_claimed already exists''');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- replies.is_adopted / adopted_points
SET @sql := IF(
    (SELECT COUNT(*) FROM information_schema.COLUMNS
     WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'replies' AND COLUMN_NAME = 'is_adopted') = 0,
    'ALTER TABLE replies ADD COLUMN is_adopted TINYINT NOT NULL DEFAULT 0 COMMENT ''0未采纳 1已采纳'' AFTER content',
    'SELECT ''replies.is_adopted already exists''');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql := IF(
    (SELECT COUNT(*) FROM information_schema.COLUMNS
     WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'replies' AND COLUMN_NAME = 'adopted_points') = 0,
    'ALTER TABLE replies ADD COLUMN adopted_points INT NOT NULL DEFAULT 0 COMMENT ''采纳获得的积分'' AFTER is_adopted',
    'SELECT ''replies.adopted_points already exists''');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 通知 type 字段加长（BOARD_BAN_APPEAL_PENDING 等超过 20 字符）
USE bbs_db;

ALTER TABLE notifications
    MODIFY COLUMN type VARCHAR(40) NOT NULL;

SELECT '✅ notifications.type 已扩展为 VARCHAR(40)' AS message;

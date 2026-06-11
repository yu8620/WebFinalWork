-- 板块级封禁与申诉（已有环境执行本文件）
USE bbs_db;

CREATE TABLE IF NOT EXISTS board_bans (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    board_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    banned_by BIGINT NOT NULL COMMENT '执行封禁的板块主',
    reason TEXT COMMENT '封禁原因',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_board_user (board_id, user_id),
    FOREIGN KEY (board_id) REFERENCES boards(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (banned_by) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS board_ban_appeals (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    board_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    content TEXT NOT NULL COMMENT '申诉说明',
    image_urls TEXT COMMENT '作证图片URL，逗号分隔，最多3张',
    status TINYINT NOT NULL DEFAULT 0 COMMENT '0待审核 1已通过 2已驳回',
    reviewer_id BIGINT NULL COMMENT '审核板块主',
    reviewer_note TEXT COMMENT '审核备注/驳回理由',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    reviewed_at DATETIME NULL,
    FOREIGN KEY (board_id) REFERENCES boards(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (reviewer_id) REFERENCES users(id) ON DELETE SET NULL
);

SELECT '✅ board_bans / board_ban_appeals 表已就绪' AS message;

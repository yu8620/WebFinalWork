-- 封禁申诉表（已有环境执行本文件）
USE bbs_db;

CREATE TABLE IF NOT EXISTS ban_appeals (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    content TEXT NOT NULL COMMENT '申诉说明',
    image_urls TEXT COMMENT '作证图片URL，逗号分隔，最多3张',
    status TINYINT NOT NULL DEFAULT 0 COMMENT '0待审核 1已通过 2已驳回',
    admin_id BIGINT NULL COMMENT '审核管理员',
    admin_note TEXT COMMENT '审核备注/驳回理由',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    reviewed_at DATETIME NULL,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (admin_id) REFERENCES users(id) ON DELETE SET NULL
);

SELECT '✅ ban_appeals 表已就绪' AS message;

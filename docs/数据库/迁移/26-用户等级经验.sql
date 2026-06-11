-- 用户等级与经验（贴吧风格，独立于积分）
USE bbs_db;

ALTER TABLE users
    ADD COLUMN experience INT NOT NULL DEFAULT 0 COMMENT '累计经验值' AFTER points,
    ADD COLUMN user_level INT NOT NULL DEFAULT 1 COMMENT '当前等级' AFTER experience;

CREATE TABLE IF NOT EXISTS experience_records (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    rule_code VARCHAR(30) NOT NULL COMMENT 'XP_SIGN_IN / XP_POST / XP_REPLY / XP_LIKE',
    amount INT NOT NULL,
    balance_after INT NOT NULL COMMENT '变更后累计经验',
    level_after INT NOT NULL COMMENT '变更后等级',
    ref_type VARCHAR(30) NULL,
    ref_id BIGINT NULL,
    remark VARCHAR(200) NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_user_date (user_id, created_at),
    INDEX idx_user_rule_date (user_id, rule_code, created_at)
);

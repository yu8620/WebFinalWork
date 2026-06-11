-- 模块C：回复与互动系统 - 数据库变更脚本
-- 在 bbs_db 中执行

USE bbs_db;

-- 1. 回复表增加楼中楼字段（引用某条具体回复）
ALTER TABLE replies
    ADD COLUMN parent_id BIGINT NULL COMMENT '父回复ID，NULL表示直接回复帖子' AFTER user_id;

-- 可选：添加自引用外键（如已有数据冲突可跳过）
-- ALTER TABLE replies ADD CONSTRAINT fk_replies_parent FOREIGN KEY (parent_id) REFERENCES replies(id) ON DELETE CASCADE;

-- 2. 消息通知表
CREATE TABLE IF NOT EXISTS notifications (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id     BIGINT       NOT NULL COMMENT '接收通知的用户ID',
    sender_id   BIGINT       NULL COMMENT '触发通知的用户ID',
    sender_name VARCHAR(50)  NULL COMMENT '触发通知的用户名',
    type        VARCHAR(20)  NOT NULL COMMENT 'REPLY/MENTION/SYSTEM',
    title       VARCHAR(200) NOT NULL COMMENT '通知标题',
    content     TEXT         NULL COMMENT '通知内容',
    post_id     BIGINT       NULL COMMENT '关联帖子ID',
    reply_id    BIGINT       NULL COMMENT '关联回复ID',
    is_read     TINYINT      NOT NULL DEFAULT 0 COMMENT '0未读 1已读',
    created_at  DATETIME     DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE INDEX idx_notifications_user_read ON notifications(user_id, is_read);
CREATE INDEX idx_notifications_created ON notifications(created_at);

-- 3. 插入一条系统欢迎通知（可选，给 admin 演示）
INSERT INTO notifications (user_id, type, title, content)
SELECT id, 'SYSTEM', '欢迎使用BBS论坛', '消息通知中心已上线，回复和@提及会在这里提醒您。'
FROM users WHERE username = 'admin' LIMIT 1;

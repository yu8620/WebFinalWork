-- ============================================
-- 点赞与收藏功能数据库设计
-- ============================================

USE bbs_db;

-- 1. 点赞表
CREATE TABLE likes (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    post_id BIGINT NOT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_user_post (user_id, post_id),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (post_id) REFERENCES posts(id) ON DELETE CASCADE
);

-- 2. 收藏表
CREATE TABLE favorites (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    post_id BIGINT NOT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_user_post (user_id, post_id),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (post_id) REFERENCES posts(id) ON DELETE CASCADE
);

-- 3. 为 posts 表增加点赞数和收藏数字段（可选，便于展示）
ALTER TABLE posts 
ADD COLUMN like_count INT DEFAULT 0 COMMENT '点赞数' AFTER view_count;

ALTER TABLE posts 
ADD COLUMN favorite_count INT DEFAULT 0 COMMENT '收藏数' AFTER like_count;

SELECT '✅ 点赞收藏功能数据库已创建' AS message;
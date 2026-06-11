-- ============================================
-- BBS论坛系统 - 完整建表脚本（含操作日志表）
-- ============================================

-- 1. 创建数据库
CREATE DATABASE IF NOT EXISTS bbs_db 
CHARACTER SET utf8mb4 
COLLATE utf8mb4_unicode_ci;

USE bbs_db;

-- 2. 用户表
CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(100) NOT NULL,
    email VARCHAR(100),
    phone VARCHAR(20),
    work_nature VARCHAR(50),
    work_location VARCHAR(100),
    contact_info VARCHAR(200),
    points INT DEFAULT 0,
    role ENUM('USER','ADMIN') DEFAULT 'USER',
    status TINYINT DEFAULT 1,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    last_login DATETIME
);

-- 3. 板块表
CREATE TABLE boards (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 4. 帖子表
CREATE TABLE posts (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    board_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    title VARCHAR(200) NOT NULL,
    content TEXT NOT NULL,
    reward_points INT DEFAULT 0,
    is_top TINYINT DEFAULT 0,
    is_essence TINYINT DEFAULT 0,
    view_count INT DEFAULT 0,
    tags VARCHAR(200) COMMENT '帖子标签（逗号分隔，如：求助,分享,讨论）',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME,
    FOREIGN KEY (board_id) REFERENCES boards(id),
    FOREIGN KEY (user_id) REFERENCES users(id)
);

-- 5. 回复表
CREATE TABLE replies (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    post_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    content TEXT NOT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (post_id) REFERENCES posts(id),
    FOREIGN KEY (user_id) REFERENCES users(id)
);

-- 6. 操作日志表
CREATE TABLE operation_logs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT COMMENT '操作用户ID',
    username VARCHAR(50) COMMENT '操作用户名',
    operation_type VARCHAR(20) COMMENT '操作类型：INSERT/UPDATE/DELETE/LOGIN',
    table_name VARCHAR(50) COMMENT '操作的表名',
    record_id BIGINT COMMENT '被操作记录的主键ID',
    description TEXT COMMENT '操作描述（人类可读）',
    ip_address VARCHAR(50) COMMENT '客户端IP地址',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间戳'
);

-- 7. 浏览历史表（新增 - 用于用户主页的浏览记录）
CREATE TABLE browse_histories (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    post_id BIGINT NOT NULL,
    post_title VARCHAR(200),
    viewed_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (post_id) REFERENCES posts(id)
);

-- ============================================
-- 初始化数据
-- ============================================

-- 默认管理员（明文密码 admin123）
INSERT INTO users (username, password, role, points) 
VALUES ('admin', 'admin123', 'ADMIN', 9999);

-- 示例板块
INSERT INTO boards (name, description) VALUES 
('Java技术', '讨论Java、Spring Boot等后端技术'),
('Web前端', 'HTML、CSS、JavaScript、Vue、React等'),
('生活杂谈', '日常分享、灌水区'),
('课程作业', 'Web程序设计大作业交流区');

-- ============================================
-- 验证
-- ============================================
SELECT '✅ 数据库创建成功！' AS message;
SELECT * FROM users;
SELECT * FROM boards;
SELECT * FROM operation_logs;
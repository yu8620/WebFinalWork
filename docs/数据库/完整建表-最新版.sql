-- ============================================
-- BBS论坛 - 完整建表脚本（最新版，2026-06-11）
-- 路径：docs/数据库/完整建表-最新版.sql
-- 新环境直接执行本文件即可，无需再跑 数据库/迁移/ 下 06~26 补丁
-- 文档索引：docs/README.md
-- ============================================

CREATE DATABASE IF NOT EXISTS bbs_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE bbs_db;

-- 用户表
CREATE TABLE IF NOT EXISTS users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(100) NOT NULL,
    email VARCHAR(100),
    phone VARCHAR(20),
    work_nature VARCHAR(50),
    work_location VARCHAR(100),
    contact_info VARCHAR(200),
    avatar VARCHAR(255),
    avatar_frame VARCHAR(50) NULL COMMENT '当前装备的头像框',
    display_badge VARCHAR(50) NULL COMMENT '当前展示的纪念徽章',
    nickname VARCHAR(50),
    bio TEXT,
    points INT DEFAULT 0,
    experience INT NOT NULL DEFAULT 0 COMMENT '累计经验值',
    user_level INT NOT NULL DEFAULT 1 COMMENT '当前等级',
    role ENUM('USER','ADMIN','BOARD_OWNER') DEFAULT 'USER',
    status TINYINT DEFAULT 1,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    last_login DATETIME
);

-- 板块表
CREATE TABLE IF NOT EXISTS boards (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    owner_id BIGINT NULL COMMENT '板块主用户ID',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (owner_id) REFERENCES users(id) ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS board_moderators (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    board_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_board_user (board_id, user_id),
    FOREIGN KEY (board_id) REFERENCES boards(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- 帖子表
CREATE TABLE IF NOT EXISTS posts (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    board_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    title VARCHAR(200) NOT NULL,
    content TEXT NOT NULL,
    reward_points INT DEFAULT 0,
    bounty_claimed TINYINT NOT NULL DEFAULT 0 COMMENT '0悬赏未发放 1已采纳发放',
    is_top TINYINT DEFAULT 0,
    is_essence TINYINT DEFAULT 0,
    audit_status TINYINT NOT NULL DEFAULT 1 COMMENT '0待审核 1已通过 2已驳回',
    view_count INT DEFAULT 0,
    like_count INT DEFAULT 0,
    favorite_count INT DEFAULT 0,
    tags VARCHAR(200),
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME,
    FOREIGN KEY (board_id) REFERENCES boards(id),
    FOREIGN KEY (user_id) REFERENCES users(id)
);

-- 回复表（含楼中楼）
CREATE TABLE IF NOT EXISTS replies (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    post_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    parent_id BIGINT NULL,
    content TEXT NOT NULL,
    is_adopted TINYINT NOT NULL DEFAULT 0 COMMENT '0未采纳 1已采纳',
    adopted_points INT NOT NULL DEFAULT 0 COMMENT '采纳获得的积分',
    like_count INT NOT NULL DEFAULT 0 COMMENT '回复点赞数',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (post_id) REFERENCES posts(id),
    FOREIGN KEY (user_id) REFERENCES users(id)
);

-- 回复点赞表
CREATE TABLE IF NOT EXISTS reply_likes (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    reply_id BIGINT NOT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_user_reply (user_id, reply_id),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (reply_id) REFERENCES replies(id) ON DELETE CASCADE
);

-- 操作日志表
CREATE TABLE IF NOT EXISTS operation_logs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT,
    username VARCHAR(50),
    operation_type VARCHAR(20),
    table_name VARCHAR(50),
    record_id BIGINT,
    description TEXT,
    ip_address VARCHAR(50),
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 浏览历史表
CREATE TABLE IF NOT EXISTS browse_histories (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    post_id BIGINT NOT NULL,
    post_title VARCHAR(200),
    viewed_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (post_id) REFERENCES posts(id)
);

-- 点赞表
CREATE TABLE IF NOT EXISTS likes (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    post_id BIGINT NOT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_user_post (user_id, post_id),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (post_id) REFERENCES posts(id) ON DELETE CASCADE
);

-- 收藏表
CREATE TABLE IF NOT EXISTS favorites (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    post_id BIGINT NOT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_user_post (user_id, post_id),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (post_id) REFERENCES posts(id) ON DELETE CASCADE
);

-- 板块级封禁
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

-- 全站封禁申诉表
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

-- 积分规则配置
CREATE TABLE IF NOT EXISTS point_rules (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    rule_code VARCHAR(50) UNIQUE NOT NULL,
    rule_name VARCHAR(100) NOT NULL,
    points INT NOT NULL DEFAULT 0,
    description VARCHAR(255),
    enabled TINYINT NOT NULL DEFAULT 1,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 积分流水
CREATE TABLE IF NOT EXISTS point_records (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    rule_code VARCHAR(50) NOT NULL,
    amount INT NOT NULL,
    balance_after INT NOT NULL,
    ref_type VARCHAR(30),
    ref_id BIGINT,
    remark VARCHAR(255),
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_user_created (user_id, created_at)
);

-- 每日签到
CREATE TABLE IF NOT EXISTS sign_ins (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    sign_date DATE NOT NULL,
    points_awarded INT NOT NULL,
    streak_days INT NOT NULL DEFAULT 1,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_user_date (user_id, sign_date),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- 积分商城
CREATE TABLE IF NOT EXISTS shop_items (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    description VARCHAR(500),
    image_url VARCHAR(255),
    item_type VARCHAR(30) NOT NULL DEFAULT 'GENERIC',
    effect_key VARCHAR(50) NULL,
    price INT NOT NULL,
    stock INT NOT NULL DEFAULT -1,
    status TINYINT NOT NULL DEFAULT 1,
    sort_order INT NOT NULL DEFAULT 0,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS shop_orders (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    item_id BIGINT NOT NULL,
    item_name VARCHAR(100) NOT NULL,
    unit_price INT NOT NULL,
    quantity INT NOT NULL DEFAULT 1,
    total_points INT NOT NULL,
    status TINYINT NOT NULL DEFAULT 1,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (item_id) REFERENCES shop_items(id)
);

CREATE TABLE IF NOT EXISTS user_rewards (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    item_id BIGINT NULL,
    item_type VARCHAR(30) NOT NULL,
    item_name VARCHAR(100) NOT NULL,
    effect_key VARCHAR(50) NULL,
    quantity INT NOT NULL DEFAULT 1,
    equipped TINYINT NOT NULL DEFAULT 0,
    order_id BIGINT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (item_id) REFERENCES shop_items(id) ON DELETE SET NULL,
    INDEX idx_user_type (user_id, item_type)
);

-- 经验流水（等级系统，独立于积分）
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

-- 消息通知表
CREATE TABLE IF NOT EXISTS notifications (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    sender_id BIGINT,
    sender_name VARCHAR(50),
    type VARCHAR(40) NOT NULL,
    title VARCHAR(200) NOT NULL,
    content TEXT,
    post_id BIGINT,
    reply_id BIGINT,
    is_read TINYINT NOT NULL DEFAULT 0,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

INSERT INTO point_rules (rule_code, rule_name, points, description, enabled) VALUES
('REGISTER', '注册奖励', 100, '新用户注册赠送', 1),
('DAILY_SIGN', '每日签到', 5, '每日签到基础奖励', 1),
('DAILY_SIGN_STREAK', '连续签到加成', 2, '每连续一天额外奖励，上限7天', 1),
('POST_APPROVED', '发帖通过', 3, '帖子审核通过后奖励作者', 1),
('REPLY_CREATE', '发表回复', 1, '每日首次发表回复奖励，同一天内多条回复不重复计分', 1),
('BOUNTY_RESERVE', '悬赏预扣', 0, '发帖设置悬赏时预扣积分', 1),
('BOUNTY_REFUND', '悬赏退还', 0, '驳回或删帖退还悬赏积分', 1),
('BOUNTY_REWARD', '悬赏采纳', 0, '楼主采纳回复发放悬赏', 1),
('SHOP_REDEEM', '商城兑换', 0, '积分商城兑换商品', 1),
('ADMIN_ADJUST', '管理员调整', 0, '管理员手动调整积分', 1);

INSERT INTO shop_items (name, description, image_url, item_type, effect_key, price, stock, status, sort_order) VALUES
('樱粉头像框', '温柔粉色光环，兑换后存入奖励仓库并可装备', '🌸', 'AVATAR_FRAME', 'frame-sakura', 45, -1, 1, 1),
('星光金框', '金色闪耀边框，全站回复与个人中心可见', '✨', 'AVATAR_FRAME', 'frame-gold', 65, -1, 1, 2),
('海洋蓝框', '清爽蓝色光晕头像框', '💎', 'AVATAR_FRAME', 'frame-blue', 55, -1, 1, 3),
('幻彩渐变框', '渐变流光边框', '🌈', 'AVATAR_FRAME', 'frame-rainbow', 90, -1, 1, 4),
('紫晶头像框', '深紫晶石质感边框', '🔮', 'AVATAR_FRAME', 'frame-purple', 70, -1, 1, 5),
('论坛纪念徽章', '兑换后收入奖励仓库，展示收藏成就', '🏅', 'BADGE', 'badge-star', 30, -1, 1, 6);

SELECT '✅ 完整数据库结构已就绪' AS message;

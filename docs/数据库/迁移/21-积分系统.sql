-- 模块D：积分与奖励系统
USE bbs_db;

-- 积分规则配置
CREATE TABLE IF NOT EXISTS point_rules (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    rule_code VARCHAR(50) UNIQUE NOT NULL,
    rule_name VARCHAR(100) NOT NULL,
    points INT NOT NULL DEFAULT 0 COMMENT '规则参考分值（实际变动以业务为准）',
    description VARCHAR(255),
    enabled TINYINT NOT NULL DEFAULT 1,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 积分流水
CREATE TABLE IF NOT EXISTS point_records (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    rule_code VARCHAR(50) NOT NULL,
    amount INT NOT NULL COMMENT '变动值，正增加负减少',
    balance_after INT NOT NULL,
    ref_type VARCHAR(30) COMMENT 'POST/REPLY/SHOP_ORDER/ADMIN/SIGN_IN',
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

-- 积分商城商品
CREATE TABLE IF NOT EXISTS shop_items (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    description VARCHAR(500),
    image_url VARCHAR(255),
    price INT NOT NULL,
    stock INT NOT NULL DEFAULT -1 COMMENT '-1 表示无限库存',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '1上架 0下架',
    sort_order INT NOT NULL DEFAULT 0,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 兑换订单
CREATE TABLE IF NOT EXISTS shop_orders (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    item_id BIGINT NOT NULL,
    item_name VARCHAR(100) NOT NULL,
    unit_price INT NOT NULL,
    quantity INT NOT NULL DEFAULT 1,
    total_points INT NOT NULL,
    status TINYINT NOT NULL DEFAULT 1 COMMENT '1已完成',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (item_id) REFERENCES shop_items(id)
);

INSERT INTO point_rules (rule_code, rule_name, points, description, enabled) VALUES
('REGISTER', '注册奖励', 100, '新用户注册赠送', 1),
('DAILY_SIGN', '每日签到', 5, '每日签到基础奖励', 1),
('DAILY_SIGN_STREAK', '连续签到加成', 2, '每连续一天额外奖励，上限7天', 1),
('POST_APPROVED', '发帖通过', 3, '帖子审核通过后奖励作者', 1),
('REPLY_CREATE', '发表回复', 1, '发表回复奖励', 1),
('BOUNTY_RESERVE', '悬赏预扣', 0, '发帖设置悬赏时预扣积分', 1),
('BOUNTY_REFUND', '悬赏退还', 0, '驳回或删帖退还悬赏积分', 1),
('BOUNTY_REWARD', '悬赏采纳', 0, '楼主采纳回复发放悬赏', 1),
('SHOP_REDEEM', '商城兑换', 0, '积分商城兑换商品', 1),
('ADMIN_ADJUST', '管理员调整', 0, '管理员手动调整积分', 1)
ON DUPLICATE KEY UPDATE rule_name = VALUES(rule_name);

INSERT INTO shop_items (name, description, image_url, price, stock, status, sort_order) VALUES
('论坛纪念徽章', '兑换后可佩戴专属徽章标识（演示道具）', '🏅', 30, -1, 1, 1),
('帖子加精体验券', '联系版主为指定帖子申请加精展示（演示道具）', '⭐', 80, 50, 1, 2),
('悬赏加成券', '下次发求助帖悬赏额外 +5 积分额度（演示道具）', '🎁', 50, 100, 1, 3),
('改名卡', '兑换后可修改一次论坛昵称（演示道具）', '✏️', 100, 20, 1, 4),
('VIP 聊天气泡', '回复区显示特殊气泡样式（演示道具）', '💬', 150, 30, 1, 5);

SELECT '✅ 积分系统表已就绪' AS message;

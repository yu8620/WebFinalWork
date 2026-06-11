-- 奖励仓库 + 头像框装备
USE bbs_db;
SET NAMES utf8mb4;

ALTER TABLE shop_items
    ADD COLUMN item_type VARCHAR(30) NOT NULL DEFAULT 'GENERIC' COMMENT 'AVATAR_FRAME/BADGE/COUPON/GENERIC' AFTER image_url,
    ADD COLUMN effect_key VARCHAR(50) NULL COMMENT '头像框样式键等' AFTER item_type;

ALTER TABLE users
    ADD COLUMN avatar_frame VARCHAR(50) NULL COMMENT '当前装备的头像框 effect_key' AFTER avatar;

CREATE TABLE IF NOT EXISTS user_rewards (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    item_id BIGINT NULL,
    item_type VARCHAR(30) NOT NULL,
    item_name VARCHAR(100) NOT NULL,
    effect_key VARCHAR(50) NULL,
    quantity INT NOT NULL DEFAULT 1,
    equipped TINYINT NOT NULL DEFAULT 0 COMMENT '头像框是否当前装备',
    order_id BIGINT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (item_id) REFERENCES shop_items(id) ON DELETE SET NULL,
    INDEX idx_user_type (user_id, item_type)
);

-- 将商城商品调整为头像框 + 纪念徽章
UPDATE shop_items SET item_type = 'AVATAR_FRAME', effect_key = 'frame-sakura', name = '樱粉头像框',
    description = '温柔粉色光环，兑换后存入奖励仓库并可装备', image_url = '🌸', price = 45, sort_order = 1 WHERE sort_order = 1;
UPDATE shop_items SET item_type = 'AVATAR_FRAME', effect_key = 'frame-gold', name = '星光金框',
    description = '金色闪耀边框，全站回复与个人中心可见', image_url = '✨', price = 65, sort_order = 2 WHERE sort_order = 2;
UPDATE shop_items SET item_type = 'AVATAR_FRAME', effect_key = 'frame-blue', name = '海洋蓝框',
    description = '清爽蓝色光晕头像框', image_url = '💎', price = 55, sort_order = 3 WHERE sort_order = 3;
UPDATE shop_items SET item_type = 'AVATAR_FRAME', effect_key = 'frame-rainbow', name = '幻彩渐变框',
    description = '渐变流光边框，论坛最靓的仔', image_url = '🌈', price = 90, sort_order = 4 WHERE sort_order = 4;
UPDATE shop_items SET item_type = 'BADGE', effect_key = 'badge-star', name = '论坛纪念徽章',
    description = '兑换后收入奖励仓库，展示收藏成就', image_url = '🏅', price = 30, sort_order = 5 WHERE sort_order = 5;

INSERT INTO shop_items (name, description, image_url, item_type, effect_key, price, stock, status, sort_order)
SELECT '紫晶头像框', '深紫晶石质感边框', '🔮', 'AVATAR_FRAME', 'frame-purple', 70, -1, 1, 6
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM shop_items WHERE effect_key = 'frame-purple');

SELECT '✅ 奖励仓库与头像框已就绪' AS message;

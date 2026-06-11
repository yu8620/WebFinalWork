-- 补全历史兑换记录到奖励仓库 + 纪念徽章展示字段
USE bbs_db;
SET NAMES utf8mb4;

ALTER TABLE users
    ADD COLUMN display_badge VARCHAR(50) NULL COMMENT '当前展示的纪念徽章 effect_key' AFTER avatar_frame;

-- 将已有 shop_orders 补写入 user_rewards（按 order_id 去重）
INSERT INTO user_rewards (user_id, item_id, item_type, item_name, effect_key, quantity, equipped, order_id, created_at)
SELECT o.user_id, o.item_id,
       COALESCE(si.item_type, 'GENERIC'),
       o.item_name,
       si.effect_key,
       o.quantity, 0, o.id, o.created_at
FROM shop_orders o
LEFT JOIN shop_items si ON o.item_id = si.id
WHERE NOT EXISTS (SELECT 1 FROM user_rewards ur WHERE ur.order_id = o.id);

-- 修正商品改版后 item_id 与类型不一致的历史仓库记录
UPDATE user_rewards ur
JOIN shop_orders o ON ur.order_id = o.id
JOIN shop_items si ON si.name = o.item_name
SET ur.item_id = si.id,
    ur.item_type = si.item_type,
    ur.item_name = si.name,
    ur.effect_key = si.effect_key;

-- 若用户尚无展示徽章，自动展示其第一枚纪念徽章
UPDATE user_rewards ur
INNER JOIN (
    SELECT user_id, MIN(id) AS first_badge_id
    FROM user_rewards
    WHERE item_type = 'BADGE' AND effect_key IS NOT NULL
    GROUP BY user_id
) t ON ur.id = t.first_badge_id
INNER JOIN users u ON u.id = ur.user_id
SET ur.equipped = 1,
    u.display_badge = ur.effect_key
WHERE u.display_badge IS NULL OR u.display_badge = '';

SELECT '✅ 仓库补全与纪念徽章字段已就绪' AS message;

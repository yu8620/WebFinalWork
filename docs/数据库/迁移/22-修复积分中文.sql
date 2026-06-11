-- 修复 PowerShell 管道执行迁移时中文乱码为 ???? 的问题
USE bbs_db;

SET NAMES utf8mb4;

UPDATE point_rules SET rule_name = '注册奖励', description = '新用户注册赠送' WHERE rule_code = 'REGISTER';
UPDATE point_rules SET rule_name = '每日签到', description = '每日签到基础奖励' WHERE rule_code = 'DAILY_SIGN';
UPDATE point_rules SET rule_name = '连续签到加成', description = '每连续一天额外奖励，上限7天' WHERE rule_code = 'DAILY_SIGN_STREAK';
UPDATE point_rules SET rule_name = '发帖通过', description = '帖子审核通过后奖励作者' WHERE rule_code = 'POST_APPROVED';
UPDATE point_rules SET rule_name = '发表回复', description = '发表回复奖励' WHERE rule_code = 'REPLY_CREATE';
UPDATE point_rules SET rule_name = '悬赏预扣', description = '发帖设置悬赏时预扣积分' WHERE rule_code = 'BOUNTY_RESERVE';
UPDATE point_rules SET rule_name = '悬赏退还', description = '驳回或删帖退还悬赏积分' WHERE rule_code = 'BOUNTY_REFUND';
UPDATE point_rules SET rule_name = '悬赏采纳', description = '楼主采纳回复发放悬赏' WHERE rule_code = 'BOUNTY_REWARD';
UPDATE point_rules SET rule_name = '商城兑换', description = '积分商城兑换商品' WHERE rule_code = 'SHOP_REDEEM';
UPDATE point_rules SET rule_name = '管理员调整', description = '管理员手动调整积分' WHERE rule_code = 'ADMIN_ADJUST';

UPDATE shop_items SET name = '论坛纪念徽章', description = '兑换后可佩戴专属徽章标识（演示道具）' WHERE sort_order = 1;
UPDATE shop_items SET name = '帖子加精体验券', description = '联系版主为指定帖子申请加精展示（演示道具）' WHERE sort_order = 2;
UPDATE shop_items SET name = '悬赏加成券', description = '下次发求助帖悬赏额外 +5 积分额度（演示道具）' WHERE sort_order = 3;
UPDATE shop_items SET name = '改名卡', description = '兑换后可修改一次论坛昵称（演示道具）' WHERE sort_order = 4;
UPDATE shop_items SET name = 'VIP 聊天气泡', description = '回复区显示特殊气泡样式（演示道具）' WHERE sort_order = 5;

SELECT '✅ 积分中文数据已修复' AS message;

-- 更新回复积分规则说明：每天仅首次回复奖励
UPDATE point_rules
SET description = '每日首次发表回复奖励，同一天内多条回复不重复计分'
WHERE rule_code = 'REPLY_CREATE';

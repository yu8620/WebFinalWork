package org.example.webfinalwork.support;

import org.example.webfinalwork.common.PointRuleCodes;

import java.util.Map;

/** 积分规则中文标签（数据库编码异常时的可靠回退） */
public final class PointRuleLabels {

    private static final Map<String, String[]> LABELS = Map.ofEntries(
            Map.entry(PointRuleCodes.REGISTER, new String[]{"注册奖励", "新用户注册赠送"}),
            Map.entry(PointRuleCodes.DAILY_SIGN, new String[]{"每日签到", "每日签到基础奖励"}),
            Map.entry(PointRuleCodes.DAILY_SIGN_STREAK, new String[]{"连续签到加成", "每连续一天额外奖励，上限7天"}),
            Map.entry(PointRuleCodes.POST_APPROVED, new String[]{"发帖通过", "帖子审核通过后奖励作者"}),
            Map.entry(PointRuleCodes.REPLY_CREATE, new String[]{"发表回复", "每日首次发表回复奖励，同一天内多条回复不重复计分"}),
            Map.entry(PointRuleCodes.BOUNTY_RESERVE, new String[]{"悬赏预扣", "发帖设置悬赏时预扣积分"}),
            Map.entry(PointRuleCodes.BOUNTY_REFUND, new String[]{"悬赏退还", "驳回或删帖退还悬赏积分"}),
            Map.entry(PointRuleCodes.BOUNTY_REWARD, new String[]{"悬赏采纳", "楼主采纳回复发放悬赏"}),
            Map.entry(PointRuleCodes.SHOP_REDEEM, new String[]{"商城兑换", "积分商城兑换商品"}),
            Map.entry(PointRuleCodes.ADMIN_ADJUST, new String[]{"管理员调整", "管理员手动调整积分"})
    );

    private PointRuleLabels() {
    }

    public static String name(String ruleCode) {
        String[] pair = LABELS.get(ruleCode);
        return pair != null ? pair[0] : ruleCode;
    }

    public static String description(String ruleCode) {
        String[] pair = LABELS.get(ruleCode);
        return pair != null ? pair[1] : "";
    }

    public static boolean isGarbled(String text) {
        return text == null || text.isBlank() || text.contains("?");
    }
}

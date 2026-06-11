package org.example.webfinalwork.support;

import org.example.webfinalwork.common.ExperienceRuleCodes;

import java.util.Map;

/** 经验规则中文标签 */
public final class ExperienceRuleLabels {

    private static final Map<String, String> LABELS = Map.of(
            ExperienceRuleCodes.SIGN_IN, "每日签到",
            ExperienceRuleCodes.POST, "发帖通过",
            ExperienceRuleCodes.REPLY, "发表回复",
            ExperienceRuleCodes.LIKE, "点赞互动"
    );

    private ExperienceRuleLabels() {
    }

    public static String name(String ruleCode) {
        return LABELS.getOrDefault(ruleCode, "经验奖励");
    }
}

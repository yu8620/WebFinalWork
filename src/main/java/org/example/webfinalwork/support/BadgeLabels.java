package org.example.webfinalwork.support;

import java.util.Map;

/** 纪念徽章展示标签 */
public final class BadgeLabels {

    private static final Map<String, String> LABELS = Map.of(
            "badge-star", "纪念徽章"
    );

    private static final Map<String, String> ICONS = Map.of(
            "badge-star", "🏅"
    );

    private BadgeLabels() {
    }

    public static String label(String effectKey) {
        if (effectKey == null || effectKey.isBlank()) {
            return "";
        }
        return LABELS.getOrDefault(effectKey, "纪念徽章");
    }

    public static String icon(String effectKey) {
        if (effectKey == null || effectKey.isBlank()) {
            return "🏅";
        }
        return ICONS.getOrDefault(effectKey, "🏅");
    }
}

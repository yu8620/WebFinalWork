package org.example.webfinalwork.support;

/**
 * 贴吧风格等级曲线：等级越高，升级所需经验越多。
 * 从 Lv1 升到 Lv2 需 50 经验，之后每级增量 +25（Lv2→3 需 75，Lv3→4 需 100…）。
 */
public final class LevelCalculator {

    public static final int MAX_LEVEL = 18;
    private static final int BASE_DELTA = 50;
    private static final int DELTA_STEP = 25;

    private LevelCalculator() {
    }

    /** 从 currentLevel 升到 currentLevel+1 所需经验 */
    public static int expDeltaForLevel(int currentLevel) {
        if (currentLevel < 1) {
            return BASE_DELTA;
        }
        if (currentLevel >= MAX_LEVEL) {
            return 0;
        }
        return BASE_DELTA + DELTA_STEP * (currentLevel - 1);
    }

    /** 达到 level 等级所需的累计经验（Lv1 = 0） */
    public static int cumulativeExpForLevel(int level) {
        if (level <= 1) {
            return 0;
        }
        int capped = Math.min(level, MAX_LEVEL);
        int total = 0;
        for (int l = 1; l < capped; l++) {
            total += expDeltaForLevel(l);
        }
        return total;
    }

    public static int levelFromExp(int totalExp) {
        int exp = Math.max(totalExp, 0);
        int level = 1;
        while (level < MAX_LEVEL && exp >= cumulativeExpForLevel(level + 1)) {
            level++;
        }
        return level;
    }

    public static boolean isMaxLevel(int level) {
        return level >= MAX_LEVEL;
    }
}

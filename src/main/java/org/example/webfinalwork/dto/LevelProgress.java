package org.example.webfinalwork.dto;

import lombok.Data;

@Data
public class LevelProgress {
    private int level;
    private int experience;
    private int expInLevel;
    private int expNeeded;
    /** 距离下一级还差多少经验 */
    private int expRemaining;
    private int progressPercent;
    private int nextLevel;
    private boolean maxLevel;
}

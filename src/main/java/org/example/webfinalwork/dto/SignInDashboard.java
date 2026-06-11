package org.example.webfinalwork.dto;

import lombok.Data;

@Data
public class SignInDashboard {
    private int balance;
    private int recentReward;
    private int level;
    private LevelProgress levelProgress;
    private int streakDays;
    private int totalDays;
    private boolean signedToday;
    private int todayCount;
    private int yesterdayCount;
    private int historicalHigh;
    private int pointsRank;
}

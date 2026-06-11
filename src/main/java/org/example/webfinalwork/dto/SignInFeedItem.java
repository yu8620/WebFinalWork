package org.example.webfinalwork.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class SignInFeedItem {
    private Long userId;
    private String username;
    private String avatar;
    private Integer totalDays;
    private Integer streakDays;
    private Integer pointsAwarded;
    private LocalDateTime createdAt;
}

package org.example.webfinalwork.entity;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class SignIn {
    private Long id;
    private Long userId;
    private LocalDate signDate;
    private Integer pointsAwarded;
    private Integer streakDays;
    private LocalDateTime createdAt;
}

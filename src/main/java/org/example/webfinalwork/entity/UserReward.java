package org.example.webfinalwork.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UserReward {
    private Long id;
    private Long userId;
    private Long itemId;
    private String itemType;
    private String itemName;
    private String effectKey;
    private Integer quantity;
    private Integer equipped;
    private Long orderId;
    private LocalDateTime createdAt;
}

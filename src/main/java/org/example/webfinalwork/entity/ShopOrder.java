package org.example.webfinalwork.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ShopOrder {
    private Long id;
    private Long userId;
    private Long itemId;
    private String itemName;
    private Integer unitPrice;
    private Integer quantity;
    private Integer totalPoints;
    private Integer status;
    private LocalDateTime createdAt;
}

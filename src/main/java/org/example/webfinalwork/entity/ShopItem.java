package org.example.webfinalwork.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ShopItem {
    private Long id;
    private String name;
    private String description;
    private String imageUrl;
    private String itemType;
    private String effectKey;
    private Integer price;
    private Integer stock;
    private Integer status;
    private Integer sortOrder;
    private LocalDateTime createdAt;
}

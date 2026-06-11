package org.example.webfinalwork.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Favorite {
    private Long id;
    private Long userId;
    private Long postId;
    private String postTitle;      // 通过 JOIN 查询获取
    private LocalDateTime createdAt;
}
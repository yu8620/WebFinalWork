package org.example.webfinalwork.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class BrowseHistory {
    private Long id;
    private Long userId;
    private Long postId;
    private String postTitle;      // 冗余字段，方便展示
    private LocalDateTime viewedAt;
}
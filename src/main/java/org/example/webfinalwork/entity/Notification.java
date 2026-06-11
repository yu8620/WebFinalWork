package org.example.webfinalwork.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Notification {
    private Long id;
    private Long userId;
    private Long senderId;
    private String senderName;
    private String type;       // REPLY, MENTION, SYSTEM
    private String title;
    private String content;
    private Long postId;
    private Long replyId;
    private Integer isRead = 0;
    private LocalDateTime createdAt;

    // 关联查询
    private String postTitle;
}

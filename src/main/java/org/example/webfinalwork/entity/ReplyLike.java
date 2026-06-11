package org.example.webfinalwork.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ReplyLike {
    private Long id;
    private Long userId;
    private Long replyId;
    private LocalDateTime createdAt;
}

package org.example.webfinalwork.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class BoardBan {
    private Long id;
    private Long boardId;
    private Long userId;
    private Long bannedBy;
    private String reason;
    private LocalDateTime createdAt;

    private String username;
    private String boardName;
    private String bannedByName;
}

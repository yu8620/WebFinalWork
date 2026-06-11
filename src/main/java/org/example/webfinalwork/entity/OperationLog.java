package org.example.webfinalwork.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class OperationLog {
    private Long id;
    private Long userId;
    private String username;
    private String operationType;   // INSERT / UPDATE / DELETE
    private String tableName;
    private Long recordId;
    private String description;
    private String ipAddress;
    private LocalDateTime createdAt;
}
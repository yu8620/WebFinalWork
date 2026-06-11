package org.example.webfinalwork.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class PointRecord {
    private Long id;
    private Long userId;
    private String ruleCode;
    private String ruleName;
    private Integer amount;
    private Integer balanceAfter;
    private String refType;
    private Long refId;
    private String remark;
    private LocalDateTime createdAt;
}

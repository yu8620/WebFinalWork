package org.example.webfinalwork.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ExperienceRecord {
    private Long id;
    private Long userId;
    private String ruleCode;
    private Integer amount;
    private Integer balanceAfter;
    private Integer levelAfter;
    private String refType;
    private Long refId;
    private String remark;
    private LocalDateTime createdAt;
}

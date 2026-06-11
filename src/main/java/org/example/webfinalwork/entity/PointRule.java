package org.example.webfinalwork.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class PointRule {
    private Long id;
    private String ruleCode;
    private String ruleName;
    private Integer points;
    private String description;
    private Integer enabled;
    private LocalDateTime createdAt;
}

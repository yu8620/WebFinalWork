package org.example.webfinalwork.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class User {
    private Long id;
    private String username;
    private String password;
    private String email;
    private String phone;
    private String workNature;
    private String workLocation;
    private String contactInfo;
    private String avatar;           // 头像路径
    private String avatarFrame;      // 装备的头像框 effect_key
    private String displayBadge;     // 展示的纪念徽章 effect_key
    private String nickname;         // 昵称
    private String bio;   // 个人简介
    private Integer points = 0;
    private Integer experience = 0;
    private Integer userLevel = 1;
    private String role = "USER";
    private Integer status = 1;
    private LocalDateTime createdAt;
    private LocalDateTime lastLogin;
}
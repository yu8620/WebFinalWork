package org.example.webfinalwork.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Post {
    private Long id;
    private Long boardId;
    private Long userId;
    private String title;
    private String content;
    private Integer rewardPoints = 0;
    /** 0=悬赏未发放 1=已采纳发放 */
    private Integer bountyClaimed = 0;
    private Integer isTop = 0;
    private Integer isEssence = 0;
    /** 0=待审核 1=已通过 2=已驳回 */
    private Integer auditStatus = 1;
    private Integer viewCount = 0;
    private Integer likeCount = 0;
    private Integer favoriteCount = 0;
    private Integer replyCount = 0;  // 回复数（评论数）
    private String tags;             // 帖子标签（逗号分隔，如：求助,分享）
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // 关联查询用
    private String username;
    private String avatar;
    private String displayBadge;
    private String boardName;
    /** 发帖人是否为该板块主（非数据库字段） */
    private Boolean authorIsBoardOwner = false;
}
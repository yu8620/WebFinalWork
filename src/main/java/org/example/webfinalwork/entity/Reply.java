package org.example.webfinalwork.entity;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
public class Reply {
    private Long id;
    private Long postId;
    private Long userId;
    private Long parentId;
    private String content;
    /** 0=未采纳 1=已采纳 */
    private Integer isAdopted = 0;
    private Integer adoptedPoints = 0;
    private Integer likeCount = 0;
    private LocalDateTime createdAt;

    // 关联查询用
    private String username;
    private String avatar;
    private String avatarFrame;
    private String displayBadge;
    private String replyToUsername;

    // 楼中楼子回复（非数据库字段）
    private List<Reply> children = new ArrayList<>();

    // 嵌套深度，0=顶级回复（非数据库字段）
    private Integer depth = 0;

    // 楼中楼缩进样式（非数据库字段，供模板直接使用）
    private String indentStyle = "";

    // 楼中楼附加 class（非数据库字段）
    private String nestedClass = "";

    // 格式化后的内容（@高亮，非数据库字段）
    private String formattedContent;

    /** 当前用户是否已点赞（非数据库字段） */
    private Boolean liked = false;

    /** 是否为帖子作者（楼主，非数据库字段） */
    private Boolean postAuthor = false;

    /** 回复者是否为该板块主（非数据库字段） */
    private Boolean authorIsBoardOwner = false;
}

package org.example.webfinalwork.entity;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@Data
public class BoardBanAppeal {
    public static final int STATUS_PENDING = 0;
    public static final int STATUS_APPROVED = 1;
    public static final int STATUS_REJECTED = 2;

    private Long id;
    private Long boardId;
    private Long userId;
    private String content;
    private String imageUrls;
    private Integer status = STATUS_PENDING;
    private Long reviewerId;
    private String reviewerNote;
    private LocalDateTime createdAt;
    private LocalDateTime reviewedAt;

    private String username;
    private String boardName;

    public List<String> getImageList() {
        if (imageUrls == null || imageUrls.isBlank()) {
            return Collections.emptyList();
        }
        return Arrays.stream(imageUrls.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
    }

    public void setImageList(List<String> images) {
        if (images == null || images.isEmpty()) {
            this.imageUrls = null;
            return;
        }
        this.imageUrls = String.join(",", images);
    }
}

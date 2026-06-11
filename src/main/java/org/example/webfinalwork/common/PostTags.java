package org.example.webfinalwork.common;

import java.util.List;

/** 帖子标签白名单（业务常量，与 Web 层解耦） */
public final class PostTags {

    public static final List<String> ALL = List.of("求助", "分享", "讨论", "公告", "技术");

    private PostTags() {
    }

    public static boolean isValid(String tag) {
        return tag != null && ALL.contains(tag.trim());
    }

    public static String normalize(String tag) {
        if (tag == null || tag.isBlank()) {
            return null;
        }
        String trimmed = tag.trim();
        return isValid(trimmed) ? trimmed : null;
    }
}

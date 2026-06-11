package org.example.webfinalwork.support;

/** 帖子列表摘要（去 HTML 标签） */
public final class PostPreview {

    private PostPreview() {
    }

    public static String of(String html, int maxLen) {
        if (html == null || html.isBlank()) {
            return "";
        }
        String text = html.replaceAll("<[^>]+>", " ")
                .replace("&nbsp;", " ")
                .replaceAll("\\s+", " ")
                .trim();
        if (text.isEmpty()) {
            return "";
        }
        if (text.length() <= maxLen) {
            return text;
        }
        return text.substring(0, maxLen) + "…";
    }
}

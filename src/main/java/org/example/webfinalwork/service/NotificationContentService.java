package org.example.webfinalwork.service;

import org.springframework.stereotype.Service;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** 回复/通知内容格式化与图片校验（从 NotificationService 拆分） */
@Service
public class NotificationContentService {

    public static final int MAX_REPLY_IMAGES = 3;

    private static final Pattern MENTION_PATTERN = Pattern.compile("@([\\w\\u4e00-\\u9fa5]{2,20})");
    private static final Pattern IMG_TAG_PATTERN = Pattern.compile(
            "<img[^>]+src=[\"']([^\"']+)[\"'][^>]*>", Pattern.CASE_INSENSITIVE);
    private static final Pattern ALLOWED_IMG_SRC = Pattern.compile("^/(static/)?uploads/[\\w.-]+$");

    public String formatMentions(String content) {
        if (content == null) {
            return "";
        }
        String escaped = restoreSafeReplyTags(escapeHtml(content));
        return MENTION_PATTERN.matcher(escaped)
                .replaceAll("<span class='mention-tag'>@$1</span>");
    }

    /** 允许回复中的段落/换行标签，其余 HTML 保持转义 */
    private String restoreSafeReplyTags(String escaped) {
        return escaped
                .replace("&lt;p&gt;", "<p>")
                .replace("&lt;/p&gt;", "</p>")
                .replace("&lt;br&gt;", "<br>")
                .replace("&lt;br/&gt;", "<br/>")
                .replace("&lt;br /&gt;", "<br/>");
    }

    public String formatReplyContent(String content) {
        if (content == null || content.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        Matcher matcher = IMG_TAG_PATTERN.matcher(content);
        int lastEnd = 0;
        while (matcher.find()) {
            sb.append(formatMentions(content.substring(lastEnd, matcher.start())));
            String src = matcher.group(1);
            if (ALLOWED_IMG_SRC.matcher(src).matches()) {
                sb.append("<img src=\"").append(escapeAttr(src))
                        .append("\" class=\"reply-img\" alt=\"回复图片\">");
            }
            lastEnd = matcher.end();
        }
        sb.append(formatMentions(content.substring(lastEnd)));
        return sb.toString();
    }

    public boolean containsImage(String content) {
        if (content == null || content.isEmpty()) {
            return false;
        }
        if (content.toLowerCase().contains("<img")) {
            return true;
        }
        return content.contains("/static/uploads/") || content.contains("/uploads/");
    }

    public int countReplyImages(String content) {
        if (content == null || content.isEmpty()) {
            return 0;
        }
        int count = 0;
        Matcher matcher = IMG_TAG_PATTERN.matcher(content);
        while (matcher.find()) {
            count++;
        }
        return count;
    }

    public void validateReplyImages(String content) {
        if (content == null) {
            return;
        }
        int imageCount = countReplyImages(content);
        if (imageCount > MAX_REPLY_IMAGES) {
            throw new IllegalArgumentException("顶级回复最多上传 " + MAX_REPLY_IMAGES + " 张图片");
        }
        Matcher matcher = IMG_TAG_PATTERN.matcher(content);
        while (matcher.find()) {
            String src = matcher.group(1);
            if (!ALLOWED_IMG_SRC.matcher(src).matches()) {
                throw new IllegalArgumentException("回复图片地址无效，请通过上传功能添加图片");
            }
        }
    }

    private String escapeHtml(String text) {
        return text
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }

    private String escapeAttr(String text) {
        return text.replace("&", "&amp;").replace("\"", "&quot;");
    }
}

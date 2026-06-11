package org.example.webfinalwork.service;

import org.springframework.stereotype.Service;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 富文本 HTML 基础消毒：移除 script/事件属性，仅保留本站上传图片
 */
@Service
public class HtmlSanitizeService {

    private static final Pattern SCRIPT_PATTERN = Pattern.compile(
            "<script[^>]*>.*?</script>", Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
    private static final Pattern EVENT_ATTR_PATTERN = Pattern.compile(
            "\\s(on\\w+)\\s*=\\s*(['\"]).*?\\2", Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
    private static final Pattern IMG_TAG_PATTERN = Pattern.compile(
            "<img([^>]+)>", Pattern.CASE_INSENSITIVE);
    private static final Pattern SRC_PATTERN = Pattern.compile(
            "src\\s*=\\s*(['\"])([^'\"]+)\\1", Pattern.CASE_INSENSITIVE);
    private static final Pattern ALLOWED_SRC = Pattern.compile("^/(static/)?uploads/.*");

    /** 纯文本字段（如帖子标题）：去除 HTML 标签并压缩空白 */
    public String sanitizePlainText(String text) {
        if (text == null || text.isEmpty()) {
            return "";
        }
        String cleaned = text.replaceAll("<[^>]+>", "");
        return cleaned.replaceAll("\\s+", " ").trim();
    }

    public String sanitize(String html) {
        if (html == null || html.isEmpty()) {
            return "";
        }
        String cleaned = html;
        cleaned = SCRIPT_PATTERN.matcher(cleaned).replaceAll("");
        cleaned = EVENT_ATTR_PATTERN.matcher(cleaned).replaceAll("");
        cleaned = sanitizeImages(cleaned);
        return cleaned;
    }

    private String sanitizeImages(String html) {
        Matcher matcher = IMG_TAG_PATTERN.matcher(html);
        StringBuilder sb = new StringBuilder();
        int last = 0;
        while (matcher.find()) {
            sb.append(html, last, matcher.start());
            String attrs = matcher.group(1);
            Matcher srcMatcher = SRC_PATTERN.matcher(attrs);
            if (srcMatcher.find()) {
                String src = srcMatcher.group(2);
                if (ALLOWED_SRC.matcher(src).matches()) {
                    sb.append("<img").append(attrs).append(">");
                }
            }
            last = matcher.end();
        }
        sb.append(html.substring(last));
        return sb.toString();
    }
}

package org.example.webfinalwork.support;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/** 申诉表单校验（全站申诉与板块申诉共用） */
public final class AppealFormSupport {

    public static final int MAX_CONTENT_LEN = 2000;
    public static final int MAX_IMAGES = 3;
    private static final Pattern ALLOWED_IMG = Pattern.compile("^/(static/)?uploads/[\\w.-]+$");

    private AppealFormSupport() {
    }

    public static String requireContent(String content) {
        String trimmed = content != null ? content.trim() : "";
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("请填写申诉说明");
        }
        if (trimmed.length() > MAX_CONTENT_LEN) {
            throw new IllegalArgumentException("申诉说明不能超过 " + MAX_CONTENT_LEN + " 字");
        }
        return trimmed;
    }

    public static List<String> parseImageUrls(String raw) {
        if (raw == null || raw.isBlank()) {
            return List.of();
        }
        List<String> images = new ArrayList<>();
        for (String part : raw.split(",")) {
            String url = part.trim();
            if (url.isEmpty()) {
                continue;
            }
            if (!ALLOWED_IMG.matcher(url).matches()) {
                throw new IllegalArgumentException("图片地址无效，请通过上传功能添加");
            }
            images.add(url);
        }
        if (images.size() > MAX_IMAGES) {
            throw new IllegalArgumentException("最多上传 " + MAX_IMAGES + " 张作证图片");
        }
        return images;
    }

    public static String joinImages(List<String> images) {
        return images == null || images.isEmpty() ? null : String.join(",", images);
    }

    public static String trimNote(String note) {
        return note != null ? note.trim() : null;
    }

    public static String requireRejectNote(String note) {
        String trimmed = trimNote(note);
        if (trimmed == null || trimmed.isEmpty()) {
            throw new IllegalArgumentException("驳回时请填写理由");
        }
        return trimmed;
    }
}

package org.example.webfinalwork.common;

/** 帖子搜索范围 */
public final class SearchScope {

    public static final String ALL = "all";
    public static final String TITLE = "title";
    public static final String CONTENT = "content";
    public static final String USERNAME = "username";
    public static final String TAG = "tag";

    private SearchScope() {
    }

    public static String normalize(String scope) {
        if (scope == null || scope.isBlank()) {
            return ALL;
        }
        return switch (scope.trim().toLowerCase()) {
            case TITLE, CONTENT, USERNAME, TAG -> scope.trim().toLowerCase();
            default -> ALL;
        };
    }

    public static String label(String scope) {
        return switch (normalize(scope)) {
            case TITLE -> "标题";
            case CONTENT -> "内容";
            case USERNAME -> "用户名";
            case TAG -> "标签";
            default -> "全部";
        };
    }
}

package org.example.webfinalwork.common;

/** 帖子搜索排序 */
public final class SearchSort {

    public static final String TIME_DESC = "desc";
    public static final String TIME_ASC = "asc";

    private SearchSort() {
    }

    public static String normalize(String sort) {
        if (TIME_ASC.equalsIgnoreCase(sort)) {
            return TIME_ASC;
        }
        return TIME_DESC;
    }

    public static String label(String sort) {
        return TIME_ASC.equals(normalize(sort)) ? "发帖时间升序" : "发帖时间降序";
    }
}

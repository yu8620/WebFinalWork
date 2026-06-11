package org.example.webfinalwork.common;

import lombok.Data;

import java.util.List;

@Data
public class PageResult<T> {
    private List<T> items;
    private int page;
    private int pageSize;
    private int total;
    private int totalPages;

    public static <T> PageResult<T> of(List<T> items, int page, int pageSize, int total) {
        PageResult<T> result = new PageResult<>();
        result.items = items;
        result.page = page;
        result.pageSize = pageSize;
        result.total = total;
        result.totalPages = pageSize > 0 ? (int) Math.ceil((double) total / pageSize) : 0;
        return result;
    }

    public boolean hasPrev() {
        return page > 1;
    }

    public boolean hasNext() {
        return page < totalPages;
    }
}

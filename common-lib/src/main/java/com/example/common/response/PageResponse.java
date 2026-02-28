package com.example.common.response;

import java.util.List;

/**
 * @deprecated Use Spring Data's Page instead. Will be removed in v2.0.
 */
@Deprecated
public class PageResponse<T> {
    private List<T> items;
    private long total;

    private PageResponse(List<T> items, long total) {
        this.items = items;
        this.total = total;
    }

    public static <T> PageResponse<T> of(List<T> items, long total) {
        return new PageResponse<>(items, total);
    }

    public List<T> getItems() {
        return items;
    }

    public void setItems(List<T> items) {
        this.items = items;
    }

    public long getTotal() {
        return total;
    }

    public void setTotal(long total) {
        this.total = total;
    }
}

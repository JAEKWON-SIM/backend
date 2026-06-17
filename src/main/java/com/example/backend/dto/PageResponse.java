package com.example.backend.dto;

import java.util.List;

public class PageResponse<T> {
    private List<T> list;
    private int total;
    private int page;
    private int size;
    private int totalPages;

    public PageResponse(List<T> list, int total, int page, int size) {
        this.list = list;
        this.total = total;
        this.page = page;
        this.size = size;
        this.totalPages = (int) Math.ceil((double) total / size);
    }

    public List<T> getList() { return list; }
    public int getTotal() { return total; }
    public int getPage() { return page; }
    public int getSize() { return size; }
    public int getTotalPages() { return totalPages; }
}

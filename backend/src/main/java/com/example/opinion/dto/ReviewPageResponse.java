package com.example.opinion.dto;

import com.example.opinion.model.ReviewRecord;
import java.util.List;

public class ReviewPageResponse {
    private List<ReviewRecord> records;
    private int page;
    private int size;
    private long total;
    private int totalPages;

    public ReviewPageResponse() {
    }

    public ReviewPageResponse(List<ReviewRecord> records, int page, int size, long total, int totalPages) {
        this.records = records;
        this.page = page;
        this.size = size;
        this.total = total;
        this.totalPages = totalPages;
    }

    public List<ReviewRecord> getRecords() { return records; }
    public void setRecords(List<ReviewRecord> records) { this.records = records; }

    public int getPage() { return page; }
    public void setPage(int page) { this.page = page; }

    public int getSize() { return size; }
    public void setSize(int size) { this.size = size; }

    public long getTotal() { return total; }
    public void setTotal(long total) { this.total = total; }

    public int getTotalPages() { return totalPages; }
    public void setTotalPages(int totalPages) { this.totalPages = totalPages; }
}

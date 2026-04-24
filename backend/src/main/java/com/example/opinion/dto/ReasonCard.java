package com.example.opinion.dto;

public class ReasonCard {
    private String reason;
    private int count;
    private String percentage;
    private String sampleComment;

    public ReasonCard() {
    }

    public ReasonCard(String reason, int count, String percentage, String sampleComment) {
        this.reason = reason;
        this.count = count;
        this.percentage = percentage;
        this.sampleComment = sampleComment;
    }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public int getCount() { return count; }
    public void setCount(int count) { this.count = count; }

    public String getPercentage() { return percentage; }
    public void setPercentage(String percentage) { this.percentage = percentage; }

    public String getSampleComment() { return sampleComment; }
    public void setSampleComment(String sampleComment) { this.sampleComment = sampleComment; }
}

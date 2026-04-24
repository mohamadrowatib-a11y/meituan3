package com.example.opinion.dto;

import java.util.List;

public class AnalyzeResponse {
    private String sentiment;
    private double score;
    private List<String> reasons;
    private String advice;

    public AnalyzeResponse() {
    }

    public AnalyzeResponse(String sentiment, double score, List<String> reasons, String advice) {
        this.sentiment = sentiment;
        this.score = score;
        this.reasons = reasons;
        this.advice = advice;
    }

    public String getSentiment() { return sentiment; }
    public void setSentiment(String sentiment) { this.sentiment = sentiment; }

    public double getScore() { return score; }
    public void setScore(double score) { this.score = score; }

    public List<String> getReasons() { return reasons; }
    public void setReasons(List<String> reasons) { this.reasons = reasons; }

    public String getAdvice() { return advice; }
    public void setAdvice(String advice) { this.advice = advice; }
}

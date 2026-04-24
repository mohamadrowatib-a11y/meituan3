package com.example.opinion.dto;

public class DailyCompareSummary {
    private int currentNegativeCount;
    private int previousNegativeCount;
    private double currentNegativeRatio;
    private double previousNegativeRatio;
    private double averageDailyNegative;
    private String trendDirection;

    public DailyCompareSummary() {
    }

    public DailyCompareSummary(int currentNegativeCount, int previousNegativeCount, double currentNegativeRatio,
                               double previousNegativeRatio, double averageDailyNegative, String trendDirection) {
        this.currentNegativeCount = currentNegativeCount;
        this.previousNegativeCount = previousNegativeCount;
        this.currentNegativeRatio = currentNegativeRatio;
        this.previousNegativeRatio = previousNegativeRatio;
        this.averageDailyNegative = averageDailyNegative;
        this.trendDirection = trendDirection;
    }

    public int getCurrentNegativeCount() { return currentNegativeCount; }
    public void setCurrentNegativeCount(int currentNegativeCount) { this.currentNegativeCount = currentNegativeCount; }

    public int getPreviousNegativeCount() { return previousNegativeCount; }
    public void setPreviousNegativeCount(int previousNegativeCount) { this.previousNegativeCount = previousNegativeCount; }

    public double getCurrentNegativeRatio() { return currentNegativeRatio; }
    public void setCurrentNegativeRatio(double currentNegativeRatio) { this.currentNegativeRatio = currentNegativeRatio; }

    public double getPreviousNegativeRatio() { return previousNegativeRatio; }
    public void setPreviousNegativeRatio(double previousNegativeRatio) { this.previousNegativeRatio = previousNegativeRatio; }

    public double getAverageDailyNegative() { return averageDailyNegative; }
    public void setAverageDailyNegative(double averageDailyNegative) { this.averageDailyNegative = averageDailyNegative; }

    public String getTrendDirection() { return trendDirection; }
    public void setTrendDirection(String trendDirection) { this.trendDirection = trendDirection; }
}

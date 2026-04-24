package com.example.opinion.dto;

public class SummaryResponse {
    private int total;
    private int positive;
    private int neutral;
    private int negative;
    private double negativeRatio;
    private String warningLevel;
    private String topRiskShop;
    private double topRiskShopNegativeRatio;

    public SummaryResponse() {
    }

    public SummaryResponse(int total, int positive, int neutral, int negative, double negativeRatio,
                           String warningLevel, String topRiskShop, double topRiskShopNegativeRatio) {
        this.total = total;
        this.positive = positive;
        this.neutral = neutral;
        this.negative = negative;
        this.negativeRatio = negativeRatio;
        this.warningLevel = warningLevel;
        this.topRiskShop = topRiskShop;
        this.topRiskShopNegativeRatio = topRiskShopNegativeRatio;
    }

    public int getTotal() { return total; }
    public void setTotal(int total) { this.total = total; }

    public int getPositive() { return positive; }
    public void setPositive(int positive) { this.positive = positive; }

    public int getNeutral() { return neutral; }
    public void setNeutral(int neutral) { this.neutral = neutral; }

    public int getNegative() { return negative; }
    public void setNegative(int negative) { this.negative = negative; }

    public double getNegativeRatio() { return negativeRatio; }
    public void setNegativeRatio(double negativeRatio) { this.negativeRatio = negativeRatio; }

    public String getWarningLevel() { return warningLevel; }
    public void setWarningLevel(String warningLevel) { this.warningLevel = warningLevel; }

    public String getTopRiskShop() { return topRiskShop; }
    public void setTopRiskShop(String topRiskShop) { this.topRiskShop = topRiskShop; }

    public double getTopRiskShopNegativeRatio() { return topRiskShopNegativeRatio; }
    public void setTopRiskShopNegativeRatio(double topRiskShopNegativeRatio) { this.topRiskShopNegativeRatio = topRiskShopNegativeRatio; }
}

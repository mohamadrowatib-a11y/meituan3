package com.example.opinion.dto;

public class ShopRiskItem {
    private String shopName;
    private int negativeCount;
    private int totalCount;
    private double negativeRatio;
    private String mainReason;

    public ShopRiskItem() {
    }

    public ShopRiskItem(String shopName, int negativeCount, int totalCount, double negativeRatio, String mainReason) {
        this.shopName = shopName;
        this.negativeCount = negativeCount;
        this.totalCount = totalCount;
        this.negativeRatio = negativeRatio;
        this.mainReason = mainReason;
    }

    public String getShopName() { return shopName; }
    public void setShopName(String shopName) { this.shopName = shopName; }

    public int getNegativeCount() { return negativeCount; }
    public void setNegativeCount(int negativeCount) { this.negativeCount = negativeCount; }

    public int getTotalCount() { return totalCount; }
    public void setTotalCount(int totalCount) { this.totalCount = totalCount; }

    public double getNegativeRatio() { return negativeRatio; }
    public void setNegativeRatio(double negativeRatio) { this.negativeRatio = negativeRatio; }

    public String getMainReason() { return mainReason; }
    public void setMainReason(String mainReason) { this.mainReason = mainReason; }
}

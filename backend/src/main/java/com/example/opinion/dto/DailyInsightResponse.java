package com.example.opinion.dto;

import com.example.opinion.model.ReviewRecord;
import java.util.ArrayList;
import java.util.List;

public class DailyInsightResponse {
    private String date;
    private int totalReviews;
    private int negativeReviewsCount;
    private double negativeRatio;
    private DailyCompareSummary compare;
    private ShopRiskItem focusShop;
    private List<ShopRiskItem> shopRiskRanking = new ArrayList<>();
    private List<ReasonCard> reasonCards = new ArrayList<>();
    private List<ReviewRecord> negativeReviews = new ArrayList<>();
    private List<String> suggestions = new ArrayList<>();

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public int getTotalReviews() { return totalReviews; }
    public void setTotalReviews(int totalReviews) { this.totalReviews = totalReviews; }

    public int getNegativeReviewsCount() { return negativeReviewsCount; }
    public void setNegativeReviewsCount(int negativeReviewsCount) { this.negativeReviewsCount = negativeReviewsCount; }

    public double getNegativeRatio() { return negativeRatio; }
    public void setNegativeRatio(double negativeRatio) { this.negativeRatio = negativeRatio; }

    public DailyCompareSummary getCompare() { return compare; }
    public void setCompare(DailyCompareSummary compare) { this.compare = compare; }

    public ShopRiskItem getFocusShop() { return focusShop; }
    public void setFocusShop(ShopRiskItem focusShop) { this.focusShop = focusShop; }

    public List<ShopRiskItem> getShopRiskRanking() { return shopRiskRanking; }
    public void setShopRiskRanking(List<ShopRiskItem> shopRiskRanking) { this.shopRiskRanking = shopRiskRanking; }

    public List<ReasonCard> getReasonCards() { return reasonCards; }
    public void setReasonCards(List<ReasonCard> reasonCards) { this.reasonCards = reasonCards; }

    public List<ReviewRecord> getNegativeReviews() { return negativeReviews; }
    public void setNegativeReviews(List<ReviewRecord> negativeReviews) { this.negativeReviews = negativeReviews; }

    public List<String> getSuggestions() { return suggestions; }
    public void setSuggestions(List<String> suggestions) { this.suggestions = suggestions; }
}

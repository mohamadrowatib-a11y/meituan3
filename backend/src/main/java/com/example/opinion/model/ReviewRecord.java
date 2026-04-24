package com.example.opinion.model;

import java.util.ArrayList;
import java.util.List;

public class ReviewRecord {
    private long id;
    private String shopName;
    private String district;
    private String orderDate;
    private int rating;
    private int deliveryMinutes;
    private String reviewText;
    private String sentiment;
    private double sentimentScore;
    private List<String> reasonTags = new ArrayList<>();

    public ReviewRecord() {
    }

    public ReviewRecord(long id, String shopName, String district, String orderDate, int rating,
                        int deliveryMinutes, String reviewText, String sentiment,
                        double sentimentScore, List<String> reasonTags) {
        this.id = id;
        this.shopName = shopName;
        this.district = district;
        this.orderDate = orderDate;
        this.rating = rating;
        this.deliveryMinutes = deliveryMinutes;
        this.reviewText = reviewText;
        this.sentiment = sentiment;
        this.sentimentScore = sentimentScore;
        this.reasonTags = reasonTags;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getShopName() { return shopName; }
    public void setShopName(String shopName) { this.shopName = shopName; }

    public String getDistrict() { return district; }
    public void setDistrict(String district) { this.district = district; }

    public String getOrderDate() { return orderDate; }
    public void setOrderDate(String orderDate) { this.orderDate = orderDate; }

    public int getRating() { return rating; }
    public void setRating(int rating) { this.rating = rating; }

    public int getDeliveryMinutes() { return deliveryMinutes; }
    public void setDeliveryMinutes(int deliveryMinutes) { this.deliveryMinutes = deliveryMinutes; }

    public String getReviewText() { return reviewText; }
    public void setReviewText(String reviewText) { this.reviewText = reviewText; }

    public String getSentiment() { return sentiment; }
    public void setSentiment(String sentiment) { this.sentiment = sentiment; }

    public double getSentimentScore() { return sentimentScore; }
    public void setSentimentScore(double sentimentScore) { this.sentimentScore = sentimentScore; }

    public List<String> getReasonTags() { return reasonTags; }
    public void setReasonTags(List<String> reasonTags) { this.reasonTags = reasonTags; }
}

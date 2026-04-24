package com.example.opinion.dto;

public class AnalyzeRequest {
    private String text;
    private int rating;
    private int deliveryMinutes;

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }

    public int getRating() { return rating; }
    public void setRating(int rating) { this.rating = rating; }

    public int getDeliveryMinutes() { return deliveryMinutes; }
    public void setDeliveryMinutes(int deliveryMinutes) { this.deliveryMinutes = deliveryMinutes; }
}

package com.example.dinzey;

import java.io.Serializable;

public class RestaurantDomain implements Serializable {
    private String title;
    private String location;
    private double rating;
    private String deliveryTime;
    private int imageResId;
    private int originalIndex; // <--- The new field

    // Updated constructor with 6 parameters
    public RestaurantDomain(String title, int imageResId, String location, double rating, String deliveryTime, int originalIndex) {
        this.title = title;
        this.imageResId = imageResId;
        this.location = location;
        this.rating = rating;
        this.deliveryTime = deliveryTime;
        this.originalIndex = originalIndex;
    }

    public int getOriginalIndex() { return originalIndex; }
    public String getTitle() { return title; }
    public String getLocation() { return location; }
    public double getRating() { return rating; }
    public String getDeliveryTime() { return deliveryTime; }
    public int getImageResId() { return imageResId; }
}
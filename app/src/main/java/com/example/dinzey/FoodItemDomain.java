package com.example.dinzey;

public class FoodItemDomain {
    private String title;
    private String description;
    private int price;
    private int imageResId;
    private String category;

    public FoodItemDomain(String title, String description, int price, int imageResId, String category) {
        this.title = title;
        this.description = description;
        this.price = price;
        this.imageResId = imageResId;
        this.category = category;
    }

    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public int getPrice() { return price; }
    public int getImageResId() { return imageResId; }
    public String getCategory() { return category; }
}
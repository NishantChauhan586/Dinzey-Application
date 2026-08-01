package com.example.dinzey;

import java.io.Serializable;
import java.util.Map;

public class Restaurant implements Serializable {
    private String name;
    private String rating;
    private String cost;
    private String address;
    private String cuisine;

    // Map structure: <CategoryName, <ItemName, FoodDetails>>
    private Map<String, Map<String, FoodItem>> menu;

    public Restaurant() {}

    public String getName() { return name; }
    public String getRating() { return rating; }
    public String getCost() { return cost; }
    public String getAddress() { return address; }
    public String getCuisine() { return cuisine; }
    public Map<String, Map<String, FoodItem>> getMenu() { return menu; }
}
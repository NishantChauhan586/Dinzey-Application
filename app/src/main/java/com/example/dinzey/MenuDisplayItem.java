package com.example.dinzey;

import java.io.Serializable;

public class MenuDisplayItem implements Serializable {
    private String categoryName;
    private String itemName;
    private String price;
    private String vegStatus;

    public MenuDisplayItem(String categoryName, String itemName, String price, String vegStatus) {
        this.categoryName = categoryName;
        this.itemName = itemName;
        this.price = price;
        this.vegStatus = vegStatus;
    }

    public String getCategoryName() { return categoryName; }
    public String getItemName() { return itemName; }
    public String getPrice() { return price; }
    public String getVegStatus() { return vegStatus; }
}
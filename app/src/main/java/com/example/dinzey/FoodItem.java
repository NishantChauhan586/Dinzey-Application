package com.example.dinzey;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;

public class FoodItem implements Serializable {
    private String price;

    @SerializedName("veg_or_non_veg")
    private String vegStatus;

    public FoodItem() {}

    public String getPrice() { return price; }
    public String getVegStatus() { return vegStatus; }
}
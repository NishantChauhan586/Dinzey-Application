package com.example.dinzey;

import java.io.Serializable;

public class CartItem implements Serializable {
    private String name;
    private double price;

    public CartItem(String name, double price) {
        this.name = name;
        this.price = price;
    }

    public String getName() { return name; }
    public double getPrice() { return price; }

    @Override
    public String toString() {
        return name + " - ₹" + (int)price;
    }
}
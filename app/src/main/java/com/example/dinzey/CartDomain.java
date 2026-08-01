package com.example.dinzey;

public class CartDomain {
    private String title;
    private int price;
    private int quantity;

    public CartDomain(String title, int price, int quantity) {
        this.title = title;
        this.price = price;
        this.quantity = quantity;
    }

    public String getTitle() { return title; }
    public int getPrice() { return price; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
}
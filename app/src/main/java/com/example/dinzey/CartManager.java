package com.example.dinzey;

import java.util.ArrayList;

public class CartManager {
    private static CartManager instance;
    private ArrayList<CartDomain> cartItems;

    // Private constructor so it can't be instantiated outside this class
    private CartManager() {
        cartItems = new ArrayList<>();
    }

    // Get the single instance of the CartManager
    public static CartManager getInstance() {
        if (instance == null) {
            instance = new CartManager();
        }
        return instance;
    }

    public ArrayList<CartDomain> getCartItems() {
        return cartItems;
    }

    public void addItem(FoodItemDomain item) {

        // Check if item already exists in the cart
        for (CartDomain cartItem : cartItems) {
            if (cartItem.getTitle().equals(item.getTitle())) {
                // Item exists, just increase quantity
                cartItem.setQuantity(cartItem.getQuantity() + 1);
                return;
            }
        }

        // If item doesn't exist, create a new CartDomain object and add it (starting with quantity 1)
        cartItems.add(new CartDomain(item.getTitle(), item.getPrice(), 1));
    }
    // OVERLOADED METHOD: Allows adding to cart using just a name and price
    public void addItem(String title, int price) {
        // 1. Check if item already exists in the cart
        for (CartDomain cartItem : cartItems) {
            if (cartItem.getTitle().equals(title)) {
                // Item exists, just increase quantity
                cartItem.setQuantity(cartItem.getQuantity() + 1);
                return;
            }
        }

        // 2. If item doesn't exist, create a new CartDomain object
        cartItems.add(new CartDomain(title, price, 1));
    }

    public void clearCart() {
        cartItems.clear();
    }
}
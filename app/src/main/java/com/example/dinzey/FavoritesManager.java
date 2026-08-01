package com.example.dinzey;

import java.util.ArrayList;

public class FavoritesManager {
    private static FavoritesManager instance;
    private ArrayList<FoodItemDomain> favoriteItems;

    private FavoritesManager() {
        favoriteItems = new ArrayList<>();
    }

    public static synchronized FavoritesManager getInstance() {
        if (instance == null) {
            instance = new FavoritesManager();
        }
        return instance;
    }

    public ArrayList<FoodItemDomain> getFavoriteItems() {
        return favoriteItems;
    }

    public void addFavorite(FoodItemDomain item) {
        for (FoodItemDomain fav : favoriteItems) {
            if (fav.getTitle().equals(item.getTitle())) {
                return; // Already in favorites
            }
        }
        favoriteItems.add(item);
    }

    public void removeFavorite(String title) {
        favoriteItems.removeIf(item -> item.getTitle().equals(title));
    }

    public boolean isFavorite(String title) {
        for (FoodItemDomain item : favoriteItems) {
            if (item.getTitle().equals(title)) {
                return true;
            }
        }
        return false;
    }
}
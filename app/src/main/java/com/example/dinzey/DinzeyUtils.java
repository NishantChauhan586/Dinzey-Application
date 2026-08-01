package com.example.dinzey;

import android.app.Activity;
import android.content.Intent;
import android.view.View;

public class DinzeyUtils {

    public static double parseRating(String ratingStr) {
        if (ratingStr == null) return 4.0;
        try {
            return Double.parseDouble(ratingStr.replaceAll("[^0-9.]", ""));
        } catch (Exception e) {
            return 4.0;
        }
    }

    public static void setupNavigation(Activity activity) {
        View navHome = activity.findViewById(R.id.navHome);
        View navExplore = activity.findViewById(R.id.navExplore);
        View navCart = activity.findViewById(R.id.navCart);
        View navProfile = activity.findViewById(R.id.navProfile);

        if (navHome == null) return;

        setNavAction(activity, navHome, HomeActivity.class);
        setNavAction(activity, navExplore, ExploreActivity.class);
        setNavAction(activity, navCart, CartActivity.class);
        setNavAction(activity, navProfile, ProfileActivity.class);
    }

    public static boolean isVeg(String name, String cuisine) {
        String n = (name != null) ? name.toLowerCase() : "";
        String c = (cuisine != null) ? cuisine.toLowerCase() : "";
        return c.contains("veg") || n.contains("pure veg");
    }

    private static void setNavAction(Activity activity, View view, Class<?> targetActivity) {
        if (view == null) return;
        view.setOnClickListener(v -> {
            if (activity.getClass().equals(targetActivity)) return;
            v.animate().scaleX(0.9f).scaleY(0.9f).setDuration(100).withEndAction(() -> {
                v.animate().scaleX(1f).scaleY(1f).setDuration(100).start();
                Intent intent = new Intent(activity, targetActivity);
                activity.startActivity(intent);
                activity.overridePendingTransition(0, 0);
            }).start();
        });
    }
}

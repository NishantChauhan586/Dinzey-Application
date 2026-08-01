package com.example.dinzey;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.PopupMenu;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class MenuActivity extends AppCompatActivity {

    private TextView tvRestName;
    private RecyclerView rvMenu;
    private List<MenuDisplayItem> displayList = new ArrayList<>();
    private MenuAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_menu_list);

        tvRestName = findViewById(R.id.tvMenuRestaurantName);
        rvMenu = findViewById(R.id.rvMenuDetails);

        int index = getIntent().getIntExtra("RESTAURANT_INDEX", -1);

        if (index != -1 && HomeActivity.allBulkRestaurants != null && index < HomeActivity.allBulkRestaurants.size()) {
            Restaurant selected = HomeActivity.allBulkRestaurants.get(index);
            tvRestName.setText(selected.getName());

            displayList.clear();
            prepareMenuList(selected);

            rvMenu.setLayoutManager(new LinearLayoutManager(this));
            adapter = new MenuAdapter(displayList);
            rvMenu.setAdapter(adapter);
            setupNavigation();
        } else {
            Log.e("DinzeyDebug", "Invalid restaurant index or list is null");
            finish();
        }
    }

    private void setupNavigation() {
        View navHome = findViewById(R.id.navHome);
        View navExplore = findViewById(R.id.navExplore);
        View navCart = findViewById(R.id.navCart);
        View navProfile = findViewById(R.id.navProfile);

        setNavAction(navHome, HomeActivity.class);
        setNavAction(navExplore, ExploreActivity.class);
        setNavAction(navCart, CartActivity.class);
        setNavAction(navProfile, ProfileActivity.class);
    }

    private void setNavAction(View view, Class<?> targetActivity) {
        if (view == null) return;
        view.setOnClickListener(v -> {
            if (this.getClass().equals(targetActivity)) return;
            v.animate().scaleX(0.9f).scaleY(0.9f).setDuration(100).withEndAction(() -> {
                v.animate().scaleX(1f).scaleY(1f).setDuration(100).start();
                startActivity(new Intent(this, targetActivity));
                overridePendingTransition(0, 0);
            }).start();
        });
    }

    private void prepareMenuList(Restaurant selectedRestaurant) {
        Map<String, Map<String, FoodItem>> fullMenu = selectedRestaurant.getMenu();

        if (fullMenu != null) {
            for (Map.Entry<String, Map<String, FoodItem>> categoryEntry : fullMenu.entrySet()) {
                String categoryName = categoryEntry.getKey();
                Map<String, FoodItem> items = categoryEntry.getValue();

                for (Map.Entry<String, FoodItem> itemEntry : items.entrySet()) {
                    String itemName = itemEntry.getKey();
                    FoodItem details = itemEntry.getValue();

                    if (details != null && details.getVegStatus() != null &&
                            details.getVegStatus().equalsIgnoreCase("Veg")) {

                        displayList.add(new MenuDisplayItem(
                                categoryName,
                                itemName,
                                details.getPrice(),
                                details.getVegStatus()
                        ));
                    }
                }
            }
        }
    }

    private static class MenuAdapter extends RecyclerView.Adapter<MenuAdapter.ViewHolder> {
        private List<MenuDisplayItem> menuList;

        public MenuAdapter(List<MenuDisplayItem> menuList) { this.menuList = menuList; }

        @NonNull @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(android.R.layout.simple_list_item_2, parent, false);
            return new ViewHolder(v);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            MenuDisplayItem item = menuList.get(position);
            holder.name.setText(item.getItemName());
            holder.details.setText("₹" + item.getPrice() + " | " + item.getCategoryName());

            holder.itemView.setOnClickListener(v -> {
                PopupMenu popup = new PopupMenu(v.getContext(), v);
                popup.getMenu().add("Add to cart");
                popup.getMenu().add("Add to favorites");

                popup.setOnMenuItemClickListener(menuItem -> {
                    if (menuItem.getTitle().equals("Add to cart")) {
                        int priceInt = 0;
                        try {
                            priceInt = Integer.parseInt(item.getPrice().replaceAll("[^0-9]", ""));
                        } catch (Exception e) {}
                        
                        CartManager.getInstance().addItem(item.getItemName(), priceInt);
                        Toast.makeText(v.getContext(), item.getItemName() + " added to cart", Toast.LENGTH_SHORT).show();
                        return true;
                    } else if (menuItem.getTitle().equals("Add to favorites")) {
                        int priceInt = 0;
                        try {
                            priceInt = Integer.parseInt(item.getPrice().replaceAll("[^0-9]", ""));
                        } catch (Exception e) {}

                        FoodItemDomain foodItem = new FoodItemDomain(
                                item.getItemName(),
                                item.getCategoryName(),
                                priceInt,
                                R.drawable.dinzey_logo,
                                item.getCategoryName()
                        );
                        FavoritesManager.getInstance().addFavorite(foodItem);
                        Toast.makeText(v.getContext(), item.getItemName() + " added to favorites", Toast.LENGTH_SHORT).show();
                        return true;
                    }
                    return false;
                });
                popup.show();
            });
        }

        @Override public int getItemCount() { return menuList.size(); }

        public static class ViewHolder extends RecyclerView.ViewHolder {
            TextView name, details;
            public ViewHolder(View itemView) {
                super(itemView);
                name = itemView.findViewById(android.R.id.text1);
                details = itemView.findViewById(android.R.id.text2);
            }
        }
    }
}
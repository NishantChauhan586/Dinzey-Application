package com.example.dinzey;

import android.util.Log;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class HomeActivity extends AppCompatActivity {

    private LinearLayout navHome, navExplore, navProfile, navCart, locationContainer;
    private Spinner locationSpinner;
    private Toolbar topToolbar;
    private RecyclerView rvCategories, rvTrending, rvTopSpots, rvFilters;
    private TextView tvFoodFactFeatured;
    private TextView tvCategoriesHeader, tvTrendingHeader, tvTopSpotsHeader;
    private View featuredOfferCard;

    public static List<Restaurant> allBulkRestaurants = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        initViews();
        setupToolbar();
        setupLocationSpinner();
        setupFilters();
        setupCategories();
        setupFoodFacts();
        setupClickAnimations();

        loadBulkData();

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.appBarLayout), (v, insets) -> {
            int top = insets.getInsets(WindowInsetsCompat.Type.systemBars()).top;
            v.setPadding(0, top, 0, 0);
            return insets;
        });
    }

    private void initViews() {
        navHome = findViewById(R.id.navHome);
        navExplore = findViewById(R.id.navExplore);
        navProfile = findViewById(R.id.navProfile);
        navCart = findViewById(R.id.navCart);
        locationContainer = findViewById(R.id.locationContainer);
        locationSpinner = findViewById(R.id.locationSpinner);
        topToolbar = findViewById(R.id.topToolbar);
        rvCategories = findViewById(R.id.rvCategories);
        rvTrending = findViewById(R.id.rvTrending);
        rvTopSpots = findViewById(R.id.rvTopSpots);
        rvFilters = findViewById(R.id.rvFilters);
        tvFoodFactFeatured = findViewById(R.id.tvFoodFactFeatured);
        tvCategoriesHeader = findViewById(R.id.tvCategoriesHeader);
        tvTrendingHeader = findViewById(R.id.tvTrendingHeader);
        tvTopSpotsHeader = findViewById(R.id.tvTopSpotsHeader);
        featuredOfferCard = findViewById(R.id.featuredOfferCard);
    }

    private void loadBulkData() {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.execute(() -> {
            Log.d("DinzeyDebug", "Started loading JSON...");
            final List<Restaurant> loadedData = JsonHelper.loadAhmedabadData(this);

            runOnUiThread(() -> {
                if (loadedData != null && !loadedData.isEmpty()) {
                    allBulkRestaurants = loadedData;
                    Log.d("DinzeyDebug", "Successfully assigned " + allBulkRestaurants.size() + " restaurants");
                    setupTopSpots();
                    updateTrendingList(locationSpinner.getSelectedItem().toString());
                    Toast.makeText(this, "Loaded " + allBulkRestaurants.size() + " restaurants!", Toast.LENGTH_SHORT).show();
                } else {
                    Log.e("DinzeyDebug", "UI Update failed: List is empty from Helper");
                }
            });
            executor.shutdown();
        });
    }

    private void updateTrendingList(String location) {
        ArrayList<RestaurantDomain> trendingList = new ArrayList<>();
        String area = location.split(",")[0].trim();

        if (allBulkRestaurants.isEmpty()) {
            trendingList.add(new RestaurantDomain("Loading...", R.drawable.dinzey_logo, area, 0.0, "-- min", -1));
        } else {
            for (int i = 0; i < allBulkRestaurants.size(); i++) {
                Restaurant res = allBulkRestaurants.get(i);
                String address = res.getAddress();
                if (address != null && address.toLowerCase().contains(area.toLowerCase())) {
                    trendingList.add(new RestaurantDomain(
                            res.getName(), R.drawable.dinzey_logo, area, DinzeyUtils.parseRating(res.getRating()), "25-30 min", i
                    ));
                }
                if (trendingList.size() >= 15) break;
            }
        }
        rvTrending.setLayoutManager(new LinearLayoutManager(this));
        rvTrending.setNestedScrollingEnabled(false);
        rvTrending.setAdapter(new RestaurantAdapter(trendingList));
    }

    private void setupTopSpots() {
        ArrayList<RestaurantDomain> topSpotsList = new ArrayList<>();
        if (allBulkRestaurants.isEmpty()) {
            topSpotsList.add(new RestaurantDomain("Dinzey Partner", R.drawable.dinzey_logo, "Ahmedabad", 4.6, "25-35 min", -1));
        } else {
            for (int i = 0; i < allBulkRestaurants.size(); i++) {
                Restaurant res = allBulkRestaurants.get(i);
                double rating = DinzeyUtils.parseRating(res.getRating());
                if (rating >= 4.0) {
                    topSpotsList.add(new RestaurantDomain(
                            res.getName(), R.drawable.dinzey_logo, res.getAddress(), rating, "40-50 min", i
                    ));
                }
                if (topSpotsList.size() >= 15) break;
            }
        }
        rvTopSpots.setLayoutManager(new LinearLayoutManager(this));
        rvTopSpots.setNestedScrollingEnabled(false);
        rvTopSpots.setAdapter(new RestaurantAdapter(topSpotsList));
    }

    private void setupFilters() {
        ArrayList<String> filters = new ArrayList<>();
        filters.add("Fast Delivery");
        filters.add("Veg Only");

        rvFilters.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        rvFilters.setAdapter(new FilterAdapter(filters));
    }

    private void applySelectedFilter(String filterType) {
        ArrayList<RestaurantDomain> filteredResults = new ArrayList<>();

        for (int i = 0; i < allBulkRestaurants.size(); i++) {
            Restaurant res = allBulkRestaurants.get(i);
            boolean matches = false;

            switch (filterType) {
                case "Veg Only":
                    if (DinzeyUtils.isVeg(res.getName(), res.getCuisine())) matches = true;
                    break;
                case "Fast Delivery":
                    if (DinzeyUtils.parseRating(res.getRating()) >= 4.0) matches = true;
                    break;
            }

            if (matches) {
                filteredResults.add(new RestaurantDomain(
                        res.getName(),
                        R.drawable.dinzey_logo,
                        res.getAddress(),
                        DinzeyUtils.parseRating(res.getRating()),
                        "20 min",
                        i
                ));
            }
            if (filteredResults.size() >= 20) break;
        }
        rvTopSpots.setAdapter(new RestaurantAdapter(filteredResults));
    }

    private void setupLocationSpinner() {
        String[] deliveryZones = {"Navrangpura, GJ", "Vastrapur, GJ", "Bopal, GJ", "Satellite, GJ", "Maninagar, GJ"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, deliveryZones);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        locationSpinner.setAdapter(adapter);

        locationSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                updateTrendingList(deliveryZones[position]);
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });

        View.OnLongClickListener mapsLongClick = v -> {
            v.performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS);
            openInMaps(locationSpinner.getSelectedItem().toString());
            return true;
        };

        locationSpinner.setOnLongClickListener(mapsLongClick);
        if (locationContainer != null) {
            locationContainer.setOnLongClickListener(mapsLongClick);
        }
    }

    private void openInMaps(String location) {
        Toast.makeText(this, "Opening " + location + " in Maps...", Toast.LENGTH_SHORT).show();
        Uri gmmIntentUri = Uri.parse("geo:0,0?q=" + Uri.encode(location + ", Ahmedabad"));
        Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
        mapIntent.setPackage("com.google.android.apps.maps");
        if (mapIntent.resolveActivity(getPackageManager()) != null) {
            startActivity(mapIntent);
        } else {
            startActivity(new Intent(Intent.ACTION_VIEW, gmmIntentUri));
        }
    }

    private void setupCategories() {
        ArrayList<CategoryDomain> categoryList = new ArrayList<>();
        categoryList.add(new CategoryDomain("Burgers", "🍔"));
        categoryList.add(new CategoryDomain("Pizzas", "🍕"));
        categoryList.add(new CategoryDomain("Pasta", "🍝"));
        categoryList.add(new CategoryDomain("Sandwiches", "🥪"));
        categoryList.add(new CategoryDomain("Beverages", "🥤"));
        categoryList.add(new CategoryDomain("Sizzlers", "🔥"));

        rvCategories.setLayoutManager(new GridLayoutManager(this, 2));
        rvCategories.setAdapter(new CategoryAdapter(categoryList));
    }

    private void setupFoodFacts() {
        String[] facts = {"Honey never spoils.", "Apples give more energy than coffee.", "French fries are Belgian."};
        if (tvFoodFactFeatured != null) tvFoodFactFeatured.setText(facts[(int) (Math.random() * facts.length)]);
    }

    private void setupClickAnimations() {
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

    private void setupToolbar() {
        setSupportActionBar(topToolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayShowTitleEnabled(false);
    }

    @Override public boolean onCreateOptionsMenu(Menu menu) { getMenuInflater().inflate(R.menu.home_menu, menu); return true; }
    @Override public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_favorites) {
            startActivity(new Intent(this, FavoritesActivity.class));
            return true;
        } else if (item.getItemId() == R.id.action_about) {
            showAboutDialog();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private class FilterAdapter extends RecyclerView.Adapter<FilterAdapter.ViewHolder> {
        private final ArrayList<String> filters;
        public FilterAdapter(ArrayList<String> filters) { this.filters = filters; }
        @NonNull @Override public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(android.R.layout.simple_list_item_1, parent, false);
            return new ViewHolder(v);
        }
        @Override public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            String f = filters.get(position);
            holder.tv.setText(f);
            holder.itemView.setOnClickListener(v -> applySelectedFilter(f));
        }
        @Override public int getItemCount() { return filters.size(); }
        class ViewHolder extends RecyclerView.ViewHolder { TextView tv; public ViewHolder(View iv) { super(iv); tv = iv.findViewById(android.R.id.text1); } }
    }

    private class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.ViewHolder> {
        private final ArrayList<CategoryDomain> list;
        public CategoryAdapter(ArrayList<CategoryDomain> list) { this.list = list; }
        @NonNull @Override public ViewHolder onCreateViewHolder(@NonNull ViewGroup p, int vt) {
            View v = LayoutInflater.from(p.getContext()).inflate(R.layout.item_category, p, false);
            return new ViewHolder(v);
        }
        @Override
        public void onBindViewHolder(@NonNull ViewHolder h, int p) {
            CategoryDomain item = list.get(p);
            h.name.setText(item.getTitle());
            h.emoji.setText(item.getEmoji());

            h.itemView.setOnClickListener(v -> {
                try {
                    Intent intent = new Intent(HomeActivity.this, CategoryResultsActivity.class);
                    intent.putExtra("CATEGORY_NAME", item.getTitle());
                    startActivity(intent);
                } catch (Exception e) {
                    Log.e("DinzeyDebug", "Transition failed: " + e.getMessage());
                    Toast.makeText(HomeActivity.this, "Could not open category", Toast.LENGTH_SHORT).show();
                }
            });
        }
        @Override public int getItemCount() { return list.size(); }
        class ViewHolder extends RecyclerView.ViewHolder { TextView name, emoji; public ViewHolder(View iv) { super(iv); name = iv.findViewById(R.id.tvCategoryName); emoji = iv.findViewById(R.id.tvCategoryEmoji); } }
    }

    public static class RestaurantAdapter extends RecyclerView.Adapter<RestaurantAdapter.ViewHolder> {
        private final ArrayList<RestaurantDomain> restaurantList;

        public RestaurantAdapter(ArrayList<RestaurantDomain> restaurantList) {
            this.restaurantList = restaurantList;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View inflate = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_restaurant, parent, false);
            return new ViewHolder(inflate);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            RestaurantDomain restaurant = restaurantList.get(position);

            holder.tvRestaurantName.setText(restaurant.getTitle());
            holder.tvLocation.setText(restaurant.getLocation());
            holder.tvRating.setText(String.valueOf(restaurant.getRating()));
            holder.tvDeliveryTime.setText(restaurant.getDeliveryTime());
            holder.ivRestaurantImage.setImageResource(restaurant.getImageResId());

            holder.itemView.setOnClickListener(v -> {
                Intent intent = new Intent(v.getContext(), MenuActivity.class);
                intent.putExtra("RESTAURANT_INDEX", restaurant.getOriginalIndex());
                v.getContext().startActivity(intent);
            });
        }

        @Override
        public int getItemCount() {
            return restaurantList.size();
        }

        public static class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvRestaurantName, tvLocation, tvRating, tvDeliveryTime;
            ImageView ivRestaurantImage;

            public ViewHolder(@NonNull View itemView) {
                super(itemView);
                tvRestaurantName = itemView.findViewById(R.id.tvRestaurantName);
                tvLocation = itemView.findViewById(R.id.tvLocation);
                tvRating = itemView.findViewById(R.id.tvRating);
                tvDeliveryTime = itemView.findViewById(R.id.tvDeliveryTime);
                ivRestaurantImage = itemView.findViewById(R.id.ivRestaurantImage);
            }
        }
    }

    private void showAboutDialog() {
        new MaterialAlertDialogBuilder(this)
                .setTitle("About Dinzey")
                .setMessage("Dinzey is Food Delivery/Restaurant app.\n\n" +
                        "This Application is developed by \nNishant Chauhan, Parita Patel and, Kavan Satwara.")
                .setPositiveButton("Awesome", (dialog, which) -> dialog.dismiss())
                .setIcon(R.drawable.dinzey_logo).show();
    }
}

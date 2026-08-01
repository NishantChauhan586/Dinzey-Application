package com.example.dinzey;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.Collections;

public class CategoryResultsActivity extends AppCompatActivity {

    private TextView tvHeader;
    private RecyclerView rvResults;
    private Button btnSort;
    private ArrayList<RestaurantDomain> filteredList = new ArrayList<>();
    private HomeActivity.RestaurantAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_category_results);

        tvHeader = findViewById(R.id.tvCategoryHeader);
        rvResults = findViewById(R.id.rvCategoryResults);
        btnSort = findViewById(R.id.btnSortByRating);

        String category = getIntent().getStringExtra("CATEGORY_NAME");

        // Safety Check 1: Ensure data is loaded and category isn't null
        if (HomeActivity.allBulkRestaurants != null && !HomeActivity.allBulkRestaurants.isEmpty()) {
            if (category != null) {
                tvHeader.setText("Best " + category + " in Ahmedabad");
                filterByCategory(category);
            }
        } else {
            Toast.makeText(this, "Data is still loading...", Toast.LENGTH_SHORT).show();
            finish();
        }

        rvResults.setLayoutManager(new LinearLayoutManager(this));
        adapter = new HomeActivity.RestaurantAdapter(filteredList);
        rvResults.setAdapter(adapter);

        btnSort.setOnClickListener(v -> sortListByRating());
        setupNavigation();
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

    private void filterByCategory(String query) {
        filteredList.clear();
        String lowerQuery = (query != null) ? query.toLowerCase() : "";

        for (int i = 0; i < HomeActivity.allBulkRestaurants.size(); i++) {
            Restaurant res = HomeActivity.allBulkRestaurants.get(i);

            // Safety Check 2: Skip restaurants with null names or cuisines
            if (res == null || res.getName() == null || res.getCuisine() == null) {
                continue;
            }

            // Now it is safe to use toLowerCase()
            if (res.getName().toLowerCase().contains(lowerQuery) ||
                    res.getCuisine().toLowerCase().contains(lowerQuery)) {

                filteredList.add(new RestaurantDomain(
                        res.getName(),
                        R.drawable.dinzey_logo,
                        res.getAddress(),
                        parseRating(res.getRating()),
                        "25-35 min",
                        i
                ));
            }
        }
    }

    private void sortListByRating() {
        // Sort from high rating (5.0) to low
        Collections.sort(filteredList, (r1, r2) ->
                Double.compare(r2.getRating(), r1.getRating()));

        adapter.notifyDataSetChanged();
        Toast.makeText(this, "Sorted by Top Rated", Toast.LENGTH_SHORT).show();
    }

    private double parseRating(String ratingStr) {
        if (ratingStr == null) return 0.0;
        try { return Double.parseDouble(ratingStr.replaceAll("[^0-9.]", "")); }
        catch (Exception e) { return 0.0; }
    }
}
package com.example.dinzey;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.view.View;
import android.widget.AdapterView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class ExploreActivity extends AppCompatActivity {
    private com.google.android.material.chip.Chip chipVegOnly;

    private EditText searchBar;
    private Spinner sortSpinner;
    private RecyclerView rvResults;
    private HomeActivity.RestaurantAdapter adapter;
    private ArrayList<RestaurantDomain> displayList = new ArrayList<>();
    private List<Restaurant> masterList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_explore);

        // Access the static data from HomeActivity
        masterList = HomeActivity.allBulkRestaurants;

        initViews();
        setupSortSpinner();
        setupSearch();

        // Initial load
        filterAndSort("");
    }

    private void initViews() {
        searchBar = findViewById(R.id.exploreSearchBar);
        sortSpinner = findViewById(R.id.sortSpinner);
        rvResults = findViewById(R.id.rvExploreResults);

        rvResults.setLayoutManager(new LinearLayoutManager(this));
        adapter = new HomeActivity.RestaurantAdapter(displayList);
        rvResults.setAdapter(adapter);
        chipVegOnly = findViewById(R.id.chipVegOnly);
        chipVegOnly.setOnCheckedChangeListener((buttonView, isChecked) -> {
            filterAndSort(searchBar.getText().toString());
        });

        // Navigation setup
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

    private void setupSortSpinner() {
        String[] options = {"Relevance", "Rating: High to Low", "Alphabetical (A-Z)"};
        ArrayAdapter<String> sortAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, options);
        sortAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        sortSpinner.setAdapter(sortAdapter);

        sortSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> p, View v, int pos, long id) {
                filterAndSort(searchBar.getText().toString());
            }
            @Override public void onNothingSelected(AdapterView<?> p) {}
        });
    }

    private void setupSearch() {
        searchBar.addTextChangedListener(new TextWatcher() {
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterAndSort(s.toString());
            }
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    private void filterAndSort(String query) {
        ArrayList<RestaurantDomain> filtered = new ArrayList<>();
        String q = query.toLowerCase().trim();
        boolean isVegOnly = chipVegOnly.isChecked();

        for (int i = 0; i < masterList.size(); i++) {
            Restaurant res = masterList.get(i);
            if (res == null) continue;

            String name = res.getName() != null ? res.getName().toLowerCase() : "";
            String cuisine = res.getCuisine() != null ? res.getCuisine().toLowerCase() : "";

            // 1. Search Match
            boolean matchesSearch = name.contains(q) || cuisine.contains(q);

            // 2. Veg Filter Match (Logic from your HomeActivity)
            boolean matchesVeg = !isVegOnly || (cuisine.contains("veg") || name.contains("pure veg"));

            if (matchesSearch && matchesVeg) {
                filtered.add(new RestaurantDomain(
                        res.getName(),
                        R.drawable.dinzey_logo,
                        res.getAddress(),
                        parseRating(res.getRating()),
                        "25-35 min",
                        i // Keeps the restaurant card click working perfectly
                ));
            }
        }

        // Sorting Logic (Rating or Alpha)
        int sortType = sortSpinner.getSelectedItemPosition();
        if (sortType == 1) {
            Collections.sort(filtered, (a, b) -> Double.compare(b.getRating(), a.getRating()));
        } else if (sortType == 2) {
            Collections.sort(filtered, (a, b) -> a.getTitle().compareToIgnoreCase(b.getTitle()));
        }

        displayList.clear();
        displayList.addAll(filtered);
        adapter.notifyDataSetChanged();
    }

    private double parseRating(String ratingStr) {
        try { return Double.parseDouble(ratingStr.replaceAll("[^0-9.]", "")); }
        catch (Exception e) { return 4.0; }
    }
}
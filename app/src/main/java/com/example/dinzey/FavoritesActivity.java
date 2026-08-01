package com.example.dinzey;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;

public class FavoritesActivity extends AppCompatActivity {

    private RecyclerView favoritesRecyclerView;
    private FavoritesAdapter favoritesAdapter;
    private ArrayList<FoodItemDomain> favoriteItems;
    private TextView tvEmptyMessage;

    // Interface for FavoritesAdapter - Moved outside to avoid static inner class error
    public interface FavoritesUpdateListener {
        void onFavoritesUpdated();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favorites);

        favoritesRecyclerView = findViewById(R.id.favoritesRecyclerView);
        tvEmptyMessage = findViewById(R.id.tvEmptyMessage);
        
        setupRecyclerView();
        checkEmptyState();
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

    private void setupRecyclerView() {
        favoriteItems = FavoritesManager.getInstance().getFavoriteItems();
        favoritesRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        
        // Updated to use the moved interface
        favoritesAdapter = new FavoritesAdapter(favoriteItems, new FavoritesUpdateListener() {
            @Override
            public void onFavoritesUpdated() {
                checkEmptyState();
            }
        });
        
        favoritesRecyclerView.setAdapter(favoritesAdapter);
    }

    private void checkEmptyState() {
        if (favoriteItems.isEmpty()) {
            tvEmptyMessage.setVisibility(View.VISIBLE);
            favoritesRecyclerView.setVisibility(View.GONE);
        } else {
            tvEmptyMessage.setVisibility(View.GONE);
            favoritesRecyclerView.setVisibility(View.VISIBLE);
        }
    }

    // Inner class for FavoritesAdapter
    private class FavoritesAdapter extends RecyclerView.Adapter<FavoritesAdapter.ViewHolder> {

        private ArrayList<FoodItemDomain> favoriteItems;
        private FavoritesUpdateListener listener;

        public FavoritesAdapter(ArrayList<FoodItemDomain> favoriteItems, FavoritesUpdateListener listener) {
            this.favoriteItems = favoriteItems;
            this.listener = listener;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_favorite, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            FoodItemDomain item = favoriteItems.get(position);

            holder.tvTitle.setText(item.getTitle());
            holder.tvDescription.setText(item.getDescription());
            holder.tvPrice.setText("₹" + item.getPrice());
            holder.ivImage.setImageResource(item.getImageResId());

            updateQuantityDisplay(holder, item.getTitle());

            holder.itemView.setOnClickListener(v -> {
                CartManager.getInstance().addItem(item);
                updateQuantityDisplay(holder, item.getTitle());
                Toast.makeText(v.getContext(), "Added " + item.getTitle() + " to cart", Toast.LENGTH_SHORT).show();
            });

            holder.btnPlus.setOnClickListener(v -> {
                CartManager.getInstance().addItem(item);
                updateQuantityDisplay(holder, item.getTitle());
            });

            holder.btnMinus.setOnClickListener(v -> {
                CartManager manager = CartManager.getInstance();
                ArrayList<CartDomain> cartItems = manager.getCartItems();
                for (CartDomain cartItem : cartItems) {
                    if (cartItem.getTitle().equals(item.getTitle())) {
                        if (cartItem.getQuantity() > 1) {
                            cartItem.setQuantity(cartItem.getQuantity() - 1);
                        } else {
                            cartItems.remove(cartItem);
                        }
                        break;
                    }
                }
                updateQuantityDisplay(holder, item.getTitle());
            });

            holder.btnRemove.setOnClickListener(v -> {
                FavoritesManager.getInstance().removeFavorite(item.getTitle());
                notifyItemRemoved(position);
                notifyItemRangeChanged(position, favoriteItems.size());
                if (listener != null) {
                    listener.onFavoritesUpdated();
                }
                Toast.makeText(v.getContext(), item.getTitle() + " removed from favorites", Toast.LENGTH_SHORT).show();
            });
        }

        private void updateQuantityDisplay(ViewHolder holder, String title) {
            int quantity = 0;
            for (CartDomain cartItem : CartManager.getInstance().getCartItems()) {
                if (cartItem.getTitle().equals(title)) {
                    quantity = cartItem.getQuantity();
                    break;
                }
            }
            holder.tvQuantity.setText(String.valueOf(quantity));
        }

        @Override
        public int getItemCount() {
            return favoriteItems.size();
        }

        public class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvTitle, tvDescription, tvPrice, tvQuantity;
            ImageView ivImage, btnRemove;
            TextView btnPlus, btnMinus;

            public ViewHolder(@NonNull View itemView) {
                super(itemView);
                tvTitle = itemView.findViewById(R.id.tvFavTitle);
                tvDescription = itemView.findViewById(R.id.tvFavDescription);
                tvPrice = itemView.findViewById(R.id.tvFavPrice);
                ivImage = itemView.findViewById(R.id.ivFavImage);
                btnRemove = itemView.findViewById(R.id.btnRemoveFav);
                tvQuantity = itemView.findViewById(R.id.tvFavQuantity);
                btnPlus = itemView.findViewById(R.id.btnFavPlus);
                btnMinus = itemView.findViewById(R.id.btnFavMinus);
            }
        }
    }
}
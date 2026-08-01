package com.example.dinzey;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;

public class  CartActivity extends AppCompatActivity {

    private RecyclerView cartRecyclerView;
    private CartAdapter cartAdapter;
    private TextView tvTotalAmount;
    private AppCompatButton btnCheckout;
    private ArrayList<CartDomain> cartItemsList;

    // Navigation Views
    private View navHome, navExplore, navProfile;

    // ✅ FIXED: The interface has been moved here, outside of the CartAdapter class
    public interface CartUpdateListener {
        void onCartUpdated(int newTotal);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        // 1. Initialize UI Components
        cartRecyclerView = findViewById(R.id.cartRecyclerView);
        tvTotalAmount = findViewById(R.id.tvTotalAmount);
        btnCheckout = findViewById(R.id.btnCheckout);

        // 2. Load Cart Data & Setup RecyclerView
        setupCartRecyclerView();

        // 3. Setup Checkout Button logic
        setupCheckout();

        // 4. Setup Navigation
        setupNavigation();
    }

    private void setupNavigation() {
        navHome = findViewById(R.id.navHome);
        navExplore = findViewById(R.id.navExplore);
        navProfile = findViewById(R.id.navProfile);

        setNavAction(navHome, HomeActivity.class);
        setNavAction(navExplore, ExploreActivity.class);
        setNavAction(navProfile, ProfileActivity.class);
    }

    private void setNavAction(View view, Class<?> targetActivity) {
        if (view == null) return;
        view.setOnClickListener(v -> {
            v.animate().scaleX(0.9f).scaleY(0.9f).setDuration(100).withEndAction(() -> {
                v.animate().scaleX(1f).scaleY(1f).setDuration(100).start();
                startActivity(new Intent(this, targetActivity));
                overridePendingTransition(0, 0);
            }).start();
        });
    }

    private void setupCartRecyclerView() {
        // Get the actual items from the Singleton Manager
        cartItemsList = CartManager.getInstance().getCartItems();

        // Set up the LayoutManager
        cartRecyclerView.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false));

        // Initialize the Adapter and implement the interface callback
        cartAdapter = new CartAdapter(cartItemsList, new CartUpdateListener() {
            @Override
            public void onCartUpdated(int newTotal) {
                tvTotalAmount.setText("₹" + newTotal);
            }
        });

        cartRecyclerView.setAdapter(cartAdapter);
        calculateInitialTotal();
    }

    private void calculateInitialTotal() {
        int initialTotal = 0;
        for (CartDomain item : cartItemsList) {
            initialTotal += (item.getPrice() * item.getQuantity());
        }
        tvTotalAmount.setText("₹" + initialTotal);
    }

    private void setupCheckout() {
        btnCheckout.setOnClickListener(v -> {
            // Check if cart is empty before checking out
            if (cartItemsList.isEmpty()) {
                Toast.makeText(CartActivity.this, "Your cart is empty!", Toast.LENGTH_SHORT).show();
                return;
            }

            // Visual feedback animation
            v.animate().scaleX(0.95f).scaleY(0.95f).setDuration(100)
                    .withEndAction(() -> {
                        v.animate().scaleX(1f).scaleY(1f).setDuration(100).start();

                        // Logic to proceed to payment gateway or success screen
                        Toast.makeText(CartActivity.this, "Option Coming Soon!", Toast.LENGTH_LONG).show();

                        // REMOVED: cartItemsList.clear(); - User wants to keep items until manual removal
                        // finish();
                    }).start();
        });
    }

    // Inner class for CartAdapter
    private class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {

        private ArrayList<CartDomain> cartItems;
        private CartUpdateListener updateListener;

        // The interface was removed from here to fix the error

        public CartAdapter(ArrayList<CartDomain> cartItems, CartUpdateListener updateListener) {
            this.cartItems = cartItems;
            this.updateListener = updateListener;
        }

        @NonNull
        @Override
        public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_cart, parent, false);
            return new CartViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
            CartDomain item = cartItems.get(position);

            holder.tvTitle.setText(item.getTitle());
            holder.tvPrice.setText("₹" + item.getPrice());
            holder.tvQuantity.setText(String.valueOf(item.getQuantity()));

            holder.btnPlus.setOnClickListener(v -> {
                animateButton(v);
                item.setQuantity(item.getQuantity() + 1);
                holder.tvQuantity.setText(String.valueOf(item.getQuantity()));
                recalculateTotal();
            });

            holder.btnMinus.setOnClickListener(v -> {
                animateButton(v);
                if (item.getQuantity() > 1) {
                    item.setQuantity(item.getQuantity() - 1);
                    holder.tvQuantity.setText(String.valueOf(item.getQuantity()));
                    recalculateTotal();
                } else {
                    cartItems.remove(position);
                    notifyItemRemoved(position);
                    notifyItemRangeChanged(position, cartItems.size());
                    recalculateTotal();
                }
            });
        }

        @Override
        public int getItemCount() {
            return cartItems.size();
        }

        private void recalculateTotal() {
            int total = 0;
            for (CartDomain item : cartItems) {
                total += (item.getPrice() * item.getQuantity());
            }
            if (updateListener != null) {
                updateListener.onCartUpdated(total);
            }
        }

        private void animateButton(View view) {
            view.animate().scaleX(0.8f).scaleY(0.8f).setDuration(100)
                    .withEndAction(() -> view.animate().scaleX(1f).scaleY(1f).setDuration(100).start())
                    .start();
        }

        public class CartViewHolder extends RecyclerView.ViewHolder {
            TextView tvTitle, tvPrice, tvQuantity, btnPlus, btnMinus;

            public CartViewHolder(@NonNull View itemView) {
                super(itemView);
                tvTitle = itemView.findViewById(R.id.tvCartItemTitle);
                tvPrice = itemView.findViewById(R.id.tvCartItemPrice);
                tvQuantity = itemView.findViewById(R.id.tvQuantity);
                btnPlus = itemView.findViewById(R.id.btnPlus);
                btnMinus = itemView.findViewById(R.id.btnMinus);
            }
        }
    }
}
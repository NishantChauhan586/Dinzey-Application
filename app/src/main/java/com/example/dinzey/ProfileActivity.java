package com.example.dinzey;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class ProfileActivity extends AppCompatActivity {

    private TextView tvUserEmail, tvUserName, tvUserBirthDate, tvUserAddress;
    private Button btnLogout;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        tvUserEmail = findViewById(R.id.tvUserEmail);
        tvUserName = findViewById(R.id.tvUserName);
        tvUserBirthDate = findViewById(R.id.tvUserBirthDate);
        tvUserAddress = findViewById(R.id.tvUserAddress);
        btnLogout = findViewById(R.id.btnLogout);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        loadUserProfile();

        btnLogout.setOnClickListener(v -> {
            mAuth.signOut();
            Toast.makeText(ProfileActivity.this, "Logged out successfully", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(ProfileActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        });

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

    private void loadUserProfile() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            tvUserEmail.setText(currentUser.getEmail());
            tvUserName.setText(currentUser.getDisplayName() != null ? currentUser.getDisplayName() : "No Name Set");

            // Fetch additional details from Firestore
            db.collection("users").document(currentUser.getUid())
                    .get()
                    .addOnSuccessListener(documentSnapshot -> {
                        if (documentSnapshot.exists()) {
                            String birthDate = documentSnapshot.getString("birthDate");
                            String address = documentSnapshot.getString("address");
                            
                            if (birthDate != null) tvUserBirthDate.setText("Birth Date: " + birthDate);
                            if (address != null) tvUserAddress.setText("Address: " + address);
                        }
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, "Error loading profile details", Toast.LENGTH_SHORT).show();
                    });
        }
    }
}
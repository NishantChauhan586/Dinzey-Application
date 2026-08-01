package com.example.dinzey;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

public class CompleteProfileActivity extends AppCompatActivity {

    private TextInputEditText inputBirthDate, inputAddress;
    private MaterialButton btnCompleteProfile;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private Calendar selectedDate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_complete_profile);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();
        selectedDate = Calendar.getInstance();

        inputBirthDate = findViewById(R.id.inputBirthDate);
        inputAddress = findViewById(R.id.inputAddress);
        btnCompleteProfile = findViewById(R.id.btnCompleteProfile);

        inputBirthDate.setOnClickListener(v -> showDatePickerDialog());

        btnCompleteProfile.setOnClickListener(v -> saveProfileInfo());
    }

    private void showDatePickerDialog() {
        final Calendar c = Calendar.getInstance();
        int year = c.get(Calendar.YEAR);
        int month = c.get(Calendar.MONTH);
        int day = c.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (view, year1, monthOfYear, dayOfMonth) -> {
                    selectedDate.set(year1, monthOfYear, dayOfMonth);
                    String date = dayOfMonth + "/" + (monthOfYear + 1) + "/" + year1;
                    inputBirthDate.setText(date);
                }, year, month, day);
        
        // Limit to past dates
        datePickerDialog.getDatePicker().setMaxDate(System.currentTimeMillis());
        datePickerDialog.show();
    }

    private void saveProfileInfo() {
        String birthDateStr = inputBirthDate.getText().toString().trim();
        String address = inputAddress.getText().toString().trim();

        if (birthDateStr.isEmpty() || address.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        // Validate Age (16+)
        if (!isAgeValid(selectedDate)) {
            Toast.makeText(this, "You must be at least 16 years old to use Dinzey.", Toast.LENGTH_LONG).show();
            return;
        }

        // Disable button to prevent multiple clicks
        btnCompleteProfile.setEnabled(false);
        btnCompleteProfile.setText("Saving...");

        FirebaseUser user = mAuth.getCurrentUser();

        if (user != null) {
            String uid = user.getUid();

            Map<String, Object> userData = new HashMap<>();
            String nameToSave = user.getDisplayName() != null ? user.getDisplayName() : "Dinzey User";
            userData.put("name", nameToSave);
            userData.put("email", user.getEmail());
            userData.put("birthDate", birthDateStr);
            userData.put("address", address);

            db.collection("users").document(uid)
                    .set(userData)
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            Toast.makeText(CompleteProfileActivity.this, "Profile completed!", Toast.LENGTH_SHORT).show();
                            startActivity(new Intent(CompleteProfileActivity.this, HomeActivity.class));
                            finish();
                        } else {
                            // FIREBASE WRITE FAILED
                            btnCompleteProfile.setEnabled(true);
                            btnCompleteProfile.setText("Start Foodie Journey");
                            String errorMsg = task.getException() != null ? task.getException().getMessage() : "Unknown Error";
                            Toast.makeText(CompleteProfileActivity.this, "DB Error: " + errorMsg, Toast.LENGTH_LONG).show();
                            android.util.Log.e("DINZEY_DEBUG", "Firestore write failed: ", task.getException());
                        }
                    });
        } else {
            // THE USER IS NULL - THIS CAUSES SILENT FAILURES
            btnCompleteProfile.setEnabled(true);
            btnCompleteProfile.setText("Start Foodie Journey");
            Toast.makeText(this, "CRITICAL ERROR: User is not logged in!", Toast.LENGTH_LONG).show();
            android.util.Log.e("DINZEY_DEBUG", "mAuth.getCurrentUser() is NULL. Check your Login/SignUp flow.");
        }
    }

    private boolean isAgeValid(Calendar birthDate) {
        Calendar today = Calendar.getInstance();
        int age = today.get(Calendar.YEAR) - birthDate.get(Calendar.YEAR);

        if (today.get(Calendar.DAY_OF_YEAR) < birthDate.get(Calendar.DAY_OF_YEAR)) {
            age--;
        }

        return age >= 16;
    }
}
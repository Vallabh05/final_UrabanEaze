package com.example.urbaneaze;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class MainDashboardActivity extends AppCompatActivity {
    private Button logoutButton;
    private TextView userName, userFlat, userSociety, userPhone;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private static final String TAG = "Homepage";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main_dashboard);

        // Initialize Firebase
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Initialize UI Components
        logoutButton = findViewById(R.id.logoutButton);
        userName = findViewById(R.id.user_name);
        userFlat = findViewById(R.id.user_flat);
        userSociety = findViewById(R.id.user_society);
        userPhone = findViewById(R.id.user_phone);

        logoutButton.setOnClickListener(view -> logoutUser());

        db = FirebaseFirestore.getInstance();
        db.enableNetwork()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Log.d("Firestore", "Network enabled");
                        fetchLoggedInUserData(); // Retry fetching data
                    } else {
                        Log.e("Firestore", "Failed to enable network", task.getException());
                    }
                });

        // Fetch and display user data
        fetchLoggedInUserData();
    }

    private void logoutUser() {
        mAuth.signOut();

        // Clear SharedPreferences
        SharedPreferences sharedPreferences = getSharedPreferences("UserSession", MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.clear();
        editor.apply();

        // Redirect to LoginActivity
        startActivity(new Intent(MainDashboardActivity.this, JoinSocietyActivity.class));
        finish();
    }

    private void fetchLoggedInUserData() {
        FirebaseUser currentUser = mAuth.getCurrentUser();

        if (currentUser == null) {
            Log.e(TAG, "User not logged in.");
            Toast.makeText(this, "Please log in to view details", Toast.LENGTH_SHORT).show();
            userName.setText("Please log in to view details");
            return;
        }

        String userId = currentUser.getUid();

        db.collection("users").document(userId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        // Get values safely
                        String name = documentSnapshot.getString("name");
                        String flatNo = documentSnapshot.getString("flatNo");
                        String society = documentSnapshot.getString("societyName");
                        String phone = documentSnapshot.getString("phoneNumber");

                        // Fallback values in case Firestore fields are missing
                        userName.setText(name != null ? name : "No Name Available");
                        userFlat.setText(flatNo != null ? "Flat No: " + flatNo : "Flat No: N/A");
                        userSociety.setText(society != null ? "Society: " + society : "Society: N/A");
                        userPhone.setText(phone != null ? "Phone: " + phone : "Phone: N/A");

                        Log.d(TAG, "User data loaded successfully.");
                    } else {
                        Log.e(TAG, "User document does not exist.");
                        Toast.makeText(this, "User data not found", Toast.LENGTH_SHORT).show();
                        userName.setText("User data not found");
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error fetching user data: " + e.getMessage(), e);
                    Toast.makeText(this, "Error loading user data", Toast.LENGTH_SHORT).show();
                    userName.setText("Error loading user data");
                });
    }
}

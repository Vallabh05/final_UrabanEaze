package com.example.urbaneaze;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.urbaneaze.LoginActivity;
import com.example.urbaneaze.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class Homepage extends AppCompatActivity {
    private Button logoutButton;

    private TextView userName, userFlat, userSociety, userPhone;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_homepage);

        mAuth = FirebaseAuth.getInstance();
        logoutButton = findViewById(R.id.logoutButton);

        logoutButton.setOnClickListener(view -> logoutUser());


        // Initialize UI Components
        userName = findViewById(R.id.user_name);
        userFlat = findViewById(R.id.user_flat);
        userSociety = findViewById(R.id.user_society);
        userPhone = findViewById(R.id.user_phone);

        // Initialize Firebase
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Fetch and display user data
        fetchLoggedInUserData();
    }

    private void logoutUser() {
        // Firebase Sign Out
        mAuth.signOut();

        // Clear SharedPreferences
        SharedPreferences sharedPreferences = getSharedPreferences("UserSession", MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.clear();
        editor.apply();

        // Redirect to LoginActivity
        startActivity(new Intent(Homepage.this, LoginActivity.class));
        finish();
    }

    private void fetchLoggedInUserData() {
        FirebaseUser currentUser = mAuth.getCurrentUser();

        if (currentUser != null) {
            String userId = currentUser.getUid();  // Get logged-in user's unique ID

            // Fetch data from Firestore where document ID matches the logged-in user's ID
            db.collection("users").document(userId)
                    .get()
                    .addOnSuccessListener(documentSnapshot -> {
                        if (documentSnapshot.exists()) {
                            // Get values from Firestore
                            String name = documentSnapshot.getString("name");
                            String flatNo = documentSnapshot.getString("flatNo");
                            String society = documentSnapshot.getString("societyName");
                            String phone = documentSnapshot.getString("phoneNumber");

                            // Set values in TextViews
                            userName.setText(name);
                            userFlat.setText("Flat No: " + flatNo);
                            userSociety.setText("Society: " + society);
                            userPhone.setText("Phone: " + phone);
                        } else {
                            userName.setText("User data not found");
                        }
                    })
                    .addOnFailureListener(e -> {
                        userName.setText("Error loading user data");
                    });
        } else {
            // If user is not logged in, prompt to log in
            userName.setText("Please log in to view details");
        }
    }
}

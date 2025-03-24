package com.example.urbaneaze.models.Watchman;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.urbaneaze.R;
import com.google.firebase.auth.FirebaseAuth;

import com.example.urbaneaze.models.Login.LoginActivity;

public class WatchmanDashboardActivity extends AppCompatActivity {

    private static final String TAG = "WatchmanDashboardActivity";

    private TextView welcomeText;
    private Button logoutButton, visitorEntryButton, securityReportsButton;
    private Button btnViewFacilityBookings;

    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_watchman_dashboard);

        mAuth = FirebaseAuth.getInstance();

        welcomeText = findViewById(R.id.welcomeText);
        logoutButton = findViewById(R.id.logoutButton);
        visitorEntryButton = findViewById(R.id.visitorEntryButton);
        securityReportsButton = findViewById(R.id.securityReportsButton);
        btnViewFacilityBookings = findViewById(R.id.btnViewFacilityBookings);

        // Get logged-in user's email from SharedPreferences
        SharedPreferences sharedPreferences = getSharedPreferences("UserSession", MODE_PRIVATE);
        String userEmail = sharedPreferences.getString("userEmail", "User");

        // Display welcome message
        welcomeText.setText("Welcome, " + userEmail);

        // Logout button functionality
        logoutButton.setOnClickListener(view -> logoutUser());

        // Visitor Entry Button (Navigate to Visitor Entry Page)
        visitorEntryButton.setOnClickListener(view -> {
            Intent intent = new Intent(WatchmanDashboardActivity.this, VisitorEntryActivity.class);
            startActivity(intent);
        });

        // Security Reports Button (Navigate to Security Reports Page)
        securityReportsButton.setOnClickListener(view -> {
            Intent intent = new Intent(WatchmanDashboardActivity.this, SecurityReportsActivity.class);
            startActivity(intent);
        });

        btnViewFacilityBookings.setOnClickListener(v -> {
            Intent intent = new Intent(WatchmanDashboardActivity.this, WatchmanFacilityBookingActivity.class);
            startActivity(intent);
        });
    }

    private void logoutUser() {
        mAuth.signOut();
        Toast.makeText(WatchmanDashboardActivity.this, "Logged out successfully", Toast.LENGTH_SHORT).show();

        // Clear user session
        SharedPreferences sharedPreferences = getSharedPreferences("UserSession", MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.clear();
        editor.apply();

        // Redirect to Login Page
        Intent intent = new Intent(WatchmanDashboardActivity.this, LoginActivity.class);
        startActivity(intent);
        finish();
    }
}

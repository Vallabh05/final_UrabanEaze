package com.example.urbaneaze.models.Watchman;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.example.urbaneaze.R;
import com.example.urbaneaze.models.Login.LoginActivity;
import com.google.firebase.auth.FirebaseAuth;

public class WatchmanDashboardActivity extends AppCompatActivity {

    private static final String TAG = "WatchmanDashboardActivity";

    private TextView welcomeText;
    private BottomNavigationView bottomNavigationView;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_watchman_dashboard);

        mAuth = FirebaseAuth.getInstance();

        welcomeText = findViewById(R.id.welcomeText);
        bottomNavigationView = findViewById(R.id.bottomNavigationView);

        // Get logged-in user's email from SharedPreferences
        SharedPreferences sharedPreferences = getSharedPreferences("UserSession", MODE_PRIVATE);
        String userEmail = sharedPreferences.getString("userEmail", "User");
        welcomeText.setText("Welcome, " + userEmail);

        // Load default fragment
        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragmentContainer, new WatchmenHomeFragment())
                    .commit();
        }

        // Handle navigation item selection
        bottomNavigationView.setOnItemSelectedListener(item -> {
            Fragment selectedFragment = null;

            if (item.getItemId() == R.id.nav_watchman_home) {
                selectedFragment = new WatchmenHomeFragment();
            } else if (item.getItemId() == R.id.nav_visitor_entry) {
                selectedFragment = new WatchmanVisitorFragment();
            } else if (item.getItemId() == R.id.nav_security_reports) {
                selectedFragment = new SecurityReportsFragment();
            }else if (item.getItemId() == R.id.nav_watchman_profile) {
                selectedFragment = new WatchmanProfileFragment();
            }

            if (selectedFragment != null) {
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragmentContainer, selectedFragment)
                        .commit();
            }

            return true;
        });

        // Logout when long pressing the welcome text
        welcomeText.setOnLongClickListener(view -> {
            logoutUser();
            return true;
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

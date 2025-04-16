package com.example.urbaneaze.models.Watchman;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.example.urbaneaze.R;
import com.example.urbaneaze.models.Common.CarEntryService;
import com.example.urbaneaze.models.Login.LoginActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;

public class WatchmanDashboardActivity extends AppCompatActivity {

    private static final int REQUEST_BT_PERMISSIONS = 100;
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

        checkPermissionsAndStartService();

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
            } else if (item.getItemId() == R.id.nav_watchman_profile) {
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

    private void checkPermissionsAndStartService() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED ||
                    ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_SCAN) != PackageManager.PERMISSION_GRANTED ||
                    ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_ADVERTISE) != PackageManager.PERMISSION_GRANTED) {

                ActivityCompat.requestPermissions(this,
                        new String[]{
                                Manifest.permission.BLUETOOTH_CONNECT,
                                Manifest.permission.BLUETOOTH_SCAN,
                                Manifest.permission.BLUETOOTH_ADVERTISE
                        },
                        REQUEST_BT_PERMISSIONS);
            } else {
                startCarEntryService();
            }
        } else {
            startCarEntryService(); // For Android < 12
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == REQUEST_BT_PERMISSIONS) {
            boolean allGranted = true;
            for (int result : grantResults) {
                if (result != PackageManager.PERMISSION_GRANTED) {
                    allGranted = false;
                    break;
                }
            }

            if (allGranted) {
                startCarEntryService();
            } else {
                Toast.makeText(this, "Bluetooth permissions are required to start scanning", Toast.LENGTH_LONG).show();
            }
        }
    }

    private void startCarEntryService() {
        SharedPreferences sharedPreferences = getSharedPreferences("UserSession", MODE_PRIVATE);
        String societyCode = sharedPreferences.getString("societyCode", "");

        Intent serviceIntent = new Intent(this, CarEntryService.class);
        serviceIntent.putExtra("societyCode", societyCode);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            ContextCompat.startForegroundService(this, serviceIntent);
        } else {
            startService(serviceIntent);
        }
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

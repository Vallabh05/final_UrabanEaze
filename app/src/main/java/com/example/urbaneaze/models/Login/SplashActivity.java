package com.example.urbaneaze.models.Login;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.animation.AlphaAnimation;
import android.widget.ImageView;

import androidx.annotation.NonNull;

import com.example.urbaneaze.R;
import com.example.urbaneaze.models.Admin.AdminDashboardActivity;
import com.example.urbaneaze.models.Members.MemberDashboardActivity;
import com.example.urbaneaze.models.Watchman.WatchmanDashboardActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.*;

public class SplashActivity extends Activity {

    private static final int SPLASH_TIME = 2500; // 2.5 seconds
    private FirebaseAuth mAuth;
    private DatabaseReference databaseRef;
    private static final String TAG = "SplashActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        ImageView logo = findViewById(R.id.logo);

        // Simple fade-in animation
        AlphaAnimation fadeIn = new AlphaAnimation(0f, 1f);
        fadeIn.setDuration(1200);
        fadeIn.setFillAfter(true);
        logo.startAnimation(fadeIn);

        mAuth = FirebaseAuth.getInstance();
        databaseRef = FirebaseDatabase.getInstance().getReference();

        new Handler().postDelayed(this::checkUserSession, SPLASH_TIME);
    }

    private void checkUserSession() {
        FirebaseUser currentUser = mAuth.getCurrentUser();

        if (currentUser != null) {
            Log.d(TAG, "User session found: " + currentUser.getUid());
            checkUserRole(currentUser.getUid());
        } else {
            startActivity(new Intent(SplashActivity.this, LoginActivity.class));
            finish();
        }
    }

    private void checkUserRole(String userId) {
        databaseRef.child("users").child(userId).child("role")
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (snapshot.exists() && "admin".equalsIgnoreCase(snapshot.getValue(String.class))) {
                            Log.d(TAG, "User is admin");
                            saveUserSessionToPrefs(userId, "admin", ""); // No society code for admin
                            navigateToDashboard(AdminDashboardActivity.class);
                        } else {
                            checkMemberOrWatchman(userId);
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Log.e(TAG, "Failed to fetch admin role", error.toException());
                        startActivity(new Intent(SplashActivity.this, LoginActivity.class));
                        finish();
                    }
                });
    }
    private void saveUserSessionToPrefs(String userId, String role, String societyCode) {
        SharedPreferences prefs = getSharedPreferences("UserSession", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString("userId", userId);
        editor.putString("role", role);
        editor.putString("societyCode", societyCode);
        editor.apply();
    }


    private void checkMemberOrWatchman(String userId) {
        databaseRef.child("societies").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                for (DataSnapshot societySnapshot : snapshot.getChildren()) {
                    String societyId = societySnapshot.getKey();
                    DataSnapshot memberSnapshot = societySnapshot.child("members").child(userId);

                    if (memberSnapshot.exists()) {
                        String role = memberSnapshot.child("role").getValue(String.class);

                        Log.d(TAG, "User role found: " + role + " in society " + societyId);

                        // Save to SharedPreferences
                        saveUserSessionToPrefs(userId, role, societyId);

                        if ("member".equalsIgnoreCase(role)) {
                            navigateToDashboard(MemberDashboardActivity.class);
                        } else if ("watchman".equalsIgnoreCase(role)) {
                            navigateToDashboard(WatchmanDashboardActivity.class);
                        } else {
                            navigateToDashboardSelection();
                        }

                        return;
                    }
                }

                // If no role found
                navigateToDashboardSelection();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "Error checking member/watchman role", error.toException());
                startActivity(new Intent(SplashActivity.this, LoginActivity.class));
                finish();
            }
        });
    }

    private void saveSocietyCodeToPrefs(String societyCode) {
        SharedPreferences prefs = getSharedPreferences("UserSession", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString("societyCode", societyCode);
        editor.apply();
    }

    private void navigateToDashboard(Class<?> activityClass) {
        Intent intent = new Intent(SplashActivity.this, activityClass);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void navigateToDashboardSelection() {
        Intent intent = new Intent(SplashActivity.this, DashboardSelectionActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}

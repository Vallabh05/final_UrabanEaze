package com.example.urbaneaze.models.Login;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.urbaneaze.R;
import com.example.urbaneaze.models.Admin.SocietyRegistrationActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import com.example.urbaneaze.models.Admin.AdminDashboardActivity;
import com.example.urbaneaze.models.Members.MemberDashboardActivity;
import com.example.urbaneaze.models.Watchman.WatchmanDashboardActivity;

public class DashboardSelectionActivity extends AppCompatActivity {
    private Button joinSocietyButton, createSocietyButton, loginButton, logoutButton;
    private FirebaseAuth mAuth;
    private DatabaseReference databaseRef;
    private String userId;

    private static final String TAG = "DashboardSelection";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.dashboard_selection_activity);

        // Initialize Firebase
        mAuth = FirebaseAuth.getInstance();
        databaseRef = FirebaseDatabase.getInstance().getReference();

        joinSocietyButton = findViewById(R.id.joinSocietyButton);
        loginButton = findViewById(R.id.loginButton);
        createSocietyButton = findViewById(R.id.createSocietyButton);
        logoutButton = findViewById(R.id.logoutButton);

        // Get the current user
        FirebaseUser currentUser = mAuth.getCurrentUser();

        if (currentUser != null) {
            userId = currentUser.getUid();
            Log.d(TAG, "User logged in, ID: " + userId);
            checkUserSocietyStatus();
        } else {
            Log.e(TAG, "No user logged in!");
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
            navigateToLogin();
        }


        // Set Click Listeners
        joinSocietyButton.setOnClickListener(v ->
                startActivity(new Intent(DashboardSelectionActivity.this, JoinSocietyActivity.class))
        );

        loginButton.setOnClickListener(v ->
                startActivity(new Intent(DashboardSelectionActivity.this, LoginActivity.class))
        );

        createSocietyButton.setOnClickListener(v ->
                startActivity(new Intent(DashboardSelectionActivity.this, SocietyRegistrationActivity.class))
        );

        logoutButton.setOnClickListener(v -> logoutUser());
    }

    private void checkUserSocietyStatus() {
        if (TextUtils.isEmpty(userId)) {
            Log.e(TAG, "User ID is null, cannot fetch data.");
            Toast.makeText(this, "User ID is missing", Toast.LENGTH_SHORT).show();
            return;
        }

        databaseRef.child("Users").child(userId).child("role")
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        String role = snapshot.getValue(String.class);
                        if (snapshot.exists()) {
                            if ("admin".equalsIgnoreCase(role)) {
                                navigateToDashboard(AdminDashboardActivity.class);
                            } else {
                                checkIfUserIsMemberOrWatchman();
                            }
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Log.e(TAG, "Error checking admin role", error.toException());
                    }
                });
    }


    private void checkIfUserIsMemberOrWatchman() {
        databaseRef.child("societies").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                boolean roleFound = false;

                for (DataSnapshot societySnapshot : snapshot.getChildren()) {
                    String societyId = societySnapshot.getKey();
                    DataSnapshot membersSnapshot = societySnapshot.child("members").child(userId);

                    if (membersSnapshot.exists()) {
                        String role = membersSnapshot.child("role").getValue(String.class);
                        Log.d(TAG, "User role found: " + role + " in society: " + societyId);

                        if ("member".equalsIgnoreCase(role)) {
                            navigateToDashboard(MemberDashboardActivity.class);
                            roleFound = true;
                            break;
                        } else if ("watchman".equalsIgnoreCase(role)) {
                            navigateToDashboard(WatchmanDashboardActivity.class);
                            roleFound = true;
                            break;
                        } else if ("pending".equalsIgnoreCase(role)) {
                            Log.d(TAG, "User is in pending approval state.");
                            navigateToDashboard(PendingApprovalActivity.class);
                            roleFound = true;
                            return; // Ensure it does not check further
                        }
                    }
                }

                if (!roleFound) {
                    Log.d(TAG, "User does not belong to any society.");
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "Error checking user role in societies", error.toException());
            }
        });
    }

    private void navigateToDashboard(Class<?> activityClass) {
        Intent intent = new Intent(DashboardSelectionActivity.this, activityClass);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }

    private void logoutUser() {
        Log.d(TAG, "User logging out...");
        mAuth.signOut();
        Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show();
        navigateToLogin();
    }

    private void navigateToLogin() {
        Intent intent = new Intent(DashboardSelectionActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }



}

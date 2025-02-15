package com.example.urbaneaze;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

public class DashboardSelectionActivity extends AppCompatActivity {
    private Button joinSocietyButton, createSocietyButton, loginButton,adminLoginButton;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private String userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.dashboard_selection_activity);

        // Initialize Firebase Auth & Firestore
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        joinSocietyButton = findViewById(R.id.joinSocietyButton);
        loginButton = findViewById(R.id.loginButton);
        createSocietyButton = findViewById(R.id.createSocietyButton);
        adminLoginButton = findViewById(R.id.adminLoginButton);

        // Get the current user
        FirebaseUser currentUser = mAuth.getCurrentUser();

        if (currentUser != null) {
            userId = currentUser.getUid();
            Log.d("FirebaseAuth", "User logged in, ID: " + userId);
            checkUserSocietyStatus();
        } else {
            Log.e("FirebaseAuth", "No user logged in!");
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(DashboardSelectionActivity.this, LoginActivity.class));
            finish();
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
    }

    private void checkUserSocietyStatus() {
        DocumentReference userRef = db.collection("users").document(userId);

        userRef.get().addOnSuccessListener(documentSnapshot -> {
            if (documentSnapshot.exists() && documentSnapshot.contains("societyId")) {
                String societyId = documentSnapshot.getString("societyId");

                if (societyId != null && !societyId.isEmpty()) {
                    Log.d("Firestore", "User belongs to society: " + societyId);
                    startActivity(new Intent(DashboardSelectionActivity.this, MainDashboardActivity.class));
                    finish();
                } else {
                    Log.d("Firestore", "User does not belong to any society.");
                }
            }
        }).addOnFailureListener(e -> {
            Log.e("Firestore", "Error fetching user data", e);
            Toast.makeText(DashboardSelectionActivity.this, "Error fetching user data", Toast.LENGTH_SHORT).show();
        });
    }
}

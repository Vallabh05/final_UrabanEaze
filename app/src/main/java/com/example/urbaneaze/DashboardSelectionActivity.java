package com.example.urbaneaze;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

public class DashboardSelectionActivity extends AppCompatActivity {
    private Button joinSocietyButton, createSocietyButton;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private String userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.dashboard_selection_activity);

        joinSocietyButton = findViewById(R.id.joinSocietyButton);
        createSocietyButton = findViewById(R.id.createSocietyButton);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            userId = currentUser.getUid();
            checkUserSocietyStatus();
        } else {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(DashboardSelectionActivity.this, JoinSocietyActivity.class));
            finish();
        }

        joinSocietyButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(DashboardSelectionActivity.this, JoinSocietyActivity.class));
            }
        });

        createSocietyButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(DashboardSelectionActivity.this, SocietyRegistrationActivity.class));
            }
        });
    }

    private void checkUserSocietyStatus() {
        DocumentReference userRef = db.collection("users").document(userId);
        userRef.get().addOnSuccessListener(documentSnapshot -> {
            if (documentSnapshot.exists()) {
                String societyId = documentSnapshot.getString("societyId");
                if (societyId != null && !societyId.isEmpty()) {
                    // User already belongs to a society, redirect to main dashboard
                    startActivity(new Intent(DashboardSelectionActivity.this, MainDashboardActivity.class));
                    finish();
                }
            }
        }).addOnFailureListener(e ->
                Toast.makeText(DashboardSelectionActivity.this, "Error fetching user data", Toast.LENGTH_SHORT).show()
        );
    }
}

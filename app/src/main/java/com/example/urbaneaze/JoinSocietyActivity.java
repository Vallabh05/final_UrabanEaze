package com.example.urbaneaze;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.HashMap;
import java.util.Map;

public class JoinSocietyActivity extends AppCompatActivity {
    private EditText societyCodeInput;
    private Button joinButton;
    private DatabaseReference databaseRef;
    private FirebaseAuth auth;
    private String userId;
    private FirebaseUser currentUser;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_join_society);

        societyCodeInput = findViewById(R.id.societyCodeInput);
        joinButton = findViewById(R.id.joinButton);
        auth = FirebaseAuth.getInstance();

        if (currentUser == null) {
            Toast.makeText(this, "Please log in first", Toast.LENGTH_SHORT).show();
            finish();  // Close activity if the user is not logged in
            return;
        }

        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            Toast.makeText(this, "You must log in first!", Toast.LENGTH_SHORT).show();
        } else {
            startActivity(new Intent(this, DashboardSelectionActivity.class));
        }

        userId = auth.getCurrentUser().getUid();
        currentUser = FirebaseAuth.getInstance().getCurrentUser();
        databaseRef = FirebaseDatabase.getInstance().getReference();

        joinButton.setOnClickListener(v -> sendJoinRequest());
    }

    private void sendJoinRequest() {
        String societyCode = societyCodeInput.getText().toString().trim();

        if (TextUtils.isEmpty(societyCode)) {
            Toast.makeText(this, "Please enter a society code", Toast.LENGTH_SHORT).show();
            return;
        }

        // Check if society exists
        databaseRef.child("societies").child(societyCode).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    // Generate a request ID
                    String requestId = databaseRef.child("joinRequests").push().getKey();
                    Map<String, Object> requestData = new HashMap<>();
                    requestData.put("userId", userId);
                    requestData.put("societyId", societyCode);
                    requestData.put("status", "pending");

                    if (requestId != null) {
                        databaseRef.child("joinRequests").child(requestId).setValue(requestData)
                                .addOnSuccessListener(aVoid -> {
                                    databaseRef.child("users").child(userId).child("role").setValue("pending");
                                    Toast.makeText(JoinSocietyActivity.this, "Request sent for approval", Toast.LENGTH_SHORT).show();
                                    finish();
                                })
                                .addOnFailureListener(e -> Toast.makeText(JoinSocietyActivity.this, "Failed to send request", Toast.LENGTH_SHORT).show());
                    }
                } else {
                    Toast.makeText(JoinSocietyActivity.this, "Invalid society code", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(JoinSocietyActivity.this, "Error checking society", Toast.LENGTH_SHORT).show();
            }
        });
    }
}

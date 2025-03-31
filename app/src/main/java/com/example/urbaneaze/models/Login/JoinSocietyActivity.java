package com.example.urbaneaze.models.Login;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.urbaneaze.R;
import com.example.urbaneaze.models.Admin.JoinRequest;
import com.example.urbaneaze.models.Members.MemberDashboardActivity;
import com.example.urbaneaze.models.Watchman.WatchmanDashboardActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.HashMap;
import java.util.Map;

import com.example.urbaneaze.models.Admin.AdminDashboardActivity;
import com.example.urbaneaze.models.Members.MemberHomeFragment;

public class JoinSocietyActivity extends AppCompatActivity {
    private EditText societyCodeInput, flatNumberInput;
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
        flatNumberInput = findViewById(R.id.flatNumberInput); // Flat number input field
        joinButton = findViewById(R.id.joinButton);
        auth = FirebaseAuth.getInstance();
        databaseRef = FirebaseDatabase.getInstance().getReference();

        currentUser = auth.getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "Please log in first", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        userId = currentUser.getUid();

        // Check user role and redirect accordingly
        checkUserRole();

        joinButton.setOnClickListener(v -> sendJoinRequest());
    }

    private void sendJoinRequest() {
        String societyCode = societyCodeInput.getText().toString().trim();
        String flatNumber = flatNumberInput.getText().toString().trim();

        if (TextUtils.isEmpty(societyCode)) {
            Toast.makeText(this, "Please enter a society code", Toast.LENGTH_SHORT).show();
            return;
        }

        if (TextUtils.isEmpty(flatNumber)) {
            Toast.makeText(this, "Please enter your flat number", Toast.LENGTH_SHORT).show();
            return;
        }

        // Check if the society exists
        databaseRef.child("societies").child(societyCode).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    checkPendingRequests(societyCode, flatNumber);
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

    private void checkPendingRequests(String societyCode, String flatNumber) {
        databaseRef.child("joinRequests").orderByChild("userId").equalTo(userId)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot requestSnapshot) {
                        boolean alreadyRequested = false;

                        if (requestSnapshot.exists()) {
                            for (DataSnapshot request : requestSnapshot.getChildren()) {
                                String requestSocietyId = request.child("societyId").getValue(String.class);
                                String requestStatus = request.child("status").getValue(String.class);

                                if (requestSocietyId != null && requestSocietyId.equals(societyCode) && "pending".equals(requestStatus)) {
                                    alreadyRequested = true;
                                    break;
                                }
                            }
                        }

                        if (alreadyRequested) {
                            Toast.makeText(JoinSocietyActivity.this, "You already have a pending request for this society.", Toast.LENGTH_SHORT).show();
                        } else {
                            sendNewJoinRequest(societyCode, flatNumber);
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Toast.makeText(JoinSocietyActivity.this, "Error checking pending requests", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void sendNewJoinRequest(String societyCode, String flatNumber) {
        databaseRef.child("Users").child(userId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    String username = snapshot.child("name").getValue(String.class);
                    String role = snapshot.child("role").getValue(String.class); // Fetch existing role

                    if (username != null) {
                        String requestId = databaseRef.child("joinRequests").push().getKey();

                        if (requestId != null) {
                            // Create join request object with flat number
                            JoinRequest joinRequest = new JoinRequest(userId, societyCode, username, role, flatNumber);
                            joinRequest.setRequestId(requestId);
                            joinRequest.setStatus("pending");

                            databaseRef.child("joinRequests").child(requestId).setValue(joinRequest)
                                    .addOnSuccessListener(aVoid -> {
                                        // Update the user node with the flat number
                                        Map<String, Object> updates = new HashMap<>();
                                        updates.put("role", "pending");
                                        updates.put("societyCode", societyCode);
                                        updates.put("flatNumber", flatNumber); // Update flat number in user data

                                        databaseRef.child("Users").child(userId).updateChildren(updates)
                                                .addOnSuccessListener(unused -> {
                                                    Toast.makeText(JoinSocietyActivity.this, "Request sent for approval", Toast.LENGTH_SHORT).show();
                                                    startActivity(new Intent(JoinSocietyActivity.this, PendingApprovalActivity.class));
                                                    finish();
                                                })
                                                .addOnFailureListener(e -> Toast.makeText(JoinSocietyActivity.this, "Failed to update user details", Toast.LENGTH_SHORT).show());
                                    })
                                    .addOnFailureListener(e -> Toast.makeText(JoinSocietyActivity.this, "Failed to send request", Toast.LENGTH_SHORT).show());
                        }
                    } else {
                        Toast.makeText(JoinSocietyActivity.this, "Username not found", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(JoinSocietyActivity.this, "User data missing", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(JoinSocietyActivity.this, "Error fetching user data", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void checkUserRole() {
        DatabaseReference userRef = databaseRef.child("Users").child(userId).child("role");

        userRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    String role = snapshot.getValue(String.class);

                    if ("admin".equalsIgnoreCase(role)) {
                        startActivity(new Intent(JoinSocietyActivity.this, AdminDashboardActivity.class));
                        finish();
                    } else if ("member".equalsIgnoreCase(role)) {
                        startActivity(new Intent(JoinSocietyActivity.this, MemberDashboardActivity.class));
                        finish();
                    } else if ("watchman".equalsIgnoreCase(role)) {
                        startActivity(new Intent(JoinSocietyActivity.this, WatchmanDashboardActivity.class));
                        finish();
                    } else if ("pending".equalsIgnoreCase(role)) {
                        Toast.makeText(JoinSocietyActivity.this, "Your request is pending approval", Toast.LENGTH_SHORT).show();
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(JoinSocietyActivity.this, "Failed to get role", Toast.LENGTH_SHORT).show();
            }
        });
    }
}

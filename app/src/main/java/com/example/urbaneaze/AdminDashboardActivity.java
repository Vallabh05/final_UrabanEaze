package com.example.urbaneaze;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AdminDashboardActivity extends AppCompatActivity {
    private RecyclerView joinRequestsRecyclerView;
    private Button approveSelectedButton, rejectSelectedButton, logoutButton;
    private DatabaseReference databaseRef;
    private TextView societyName;
    private String adminSocietyCode;
    private List<JoinRequest> joinRequests = new ArrayList<>();
    private JoinRequestAdapter adapter;
    private FirebaseAuth mAuth;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        joinRequestsRecyclerView = findViewById(R.id.joinRequestsRecyclerView);
        approveSelectedButton = findViewById(R.id.approveSelectedButton);
        rejectSelectedButton = findViewById(R.id.rejectSelectedButton);
        logoutButton = findViewById(R.id.logoutButton);
        societyName=findViewById(R.id.societyNameText);

        joinRequestsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new JoinRequestAdapter(joinRequests);
        joinRequestsRecyclerView.setAdapter(adapter);

        mAuth = FirebaseAuth.getInstance();
        databaseRef = FirebaseDatabase.getInstance().getReference();

        fetchAdminSocietyCode();

        approveSelectedButton.setOnClickListener(v -> updateSelectedRequests("approved"));
        rejectSelectedButton.setOnClickListener(v -> updateSelectedRequests("rejected"));

        logoutButton.setOnClickListener(v -> {
            mAuth.signOut();
            Toast.makeText(AdminDashboardActivity.this, "Logged Out Successfully", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(AdminDashboardActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }

    private void fetchAdminSocietyCode() {
        databaseRef.child("Users").child(mAuth.getCurrentUser().getUid())
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (snapshot.exists() && snapshot.child("societyCode").exists()) {
                            adminSocietyCode = snapshot.child("societyCode").getValue(String.class);

                            // Fetch Society Name
                            fetchSocietyName(adminSocietyCode);

                            fetchJoinRequests();
                        } else {
                            Toast.makeText(AdminDashboardActivity.this, "Society code not found for admin", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Toast.makeText(AdminDashboardActivity.this, "Error loading admin data", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void fetchSocietyName(String societyCode) {
        databaseRef.child("societies").child(societyCode).child("societyName")
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (snapshot.exists() && snapshot.getValue() != null) {
                            societyName.setText(snapshot.getValue(String.class));
                        } else {
                            societyName.setText("Society Name Not Found");
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Toast.makeText(AdminDashboardActivity.this, "Error fetching society name", Toast.LENGTH_SHORT).show();
                    }
                });
    }


    private void fetchJoinRequests() {
        if (adminSocietyCode == null) {
            Log.e("AdminDashboard", "fetchJoinRequests: adminSocietyCode is null");
            return;
        }

        databaseRef.child("joinRequests").orderByChild("status").equalTo("pending")
                .addValueEventListener(new ValueEventListener() { // 🔹 Change here for real-time updates
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        joinRequests.clear();
                        List<JoinRequest> tempRequests = new ArrayList<>();

                        for (DataSnapshot requestSnapshot : snapshot.getChildren()) {
                            JoinRequest request = requestSnapshot.getValue(JoinRequest.class);
                            if (request != null) {
                                request.setRequestId(requestSnapshot.getKey());
                                if (request.getSocietyId() != null && request.getSocietyId().equals(adminSocietyCode)) {
                                    tempRequests.add(request);
                                }
                            }
                        }

                        if (tempRequests.isEmpty()) {
                            Toast.makeText(AdminDashboardActivity.this, "No pending requests found", Toast.LENGTH_SHORT).show();
                        } else {
                            fetchUsernames(tempRequests);
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Toast.makeText(AdminDashboardActivity.this, "Error loading requests", Toast.LENGTH_SHORT).show();
                    }
                });
    }


    private void fetchUsernames(List<JoinRequest> requests) {
        final int[] completedRequests = {0};

        for (JoinRequest request : requests) {
            databaseRef.child("Users").child(request.getUserId()).child("name") // FIXED: Correct case
                    .addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot snapshot) {
                            if (snapshot.exists() && snapshot.getValue() != null) {
                                request.setUserName(snapshot.getValue(String.class));
                            } else {
                                request.setUserName("Unknown");
                            }

                            completedRequests[0]++;
                            if (completedRequests[0] == requests.size()) {
                                joinRequests.clear();
                                joinRequests.addAll(requests);
                                adapter.notifyDataSetChanged();
                            }
                        }

                        @Override
                        public void onCancelled(@NonNull DatabaseError error) {
                            Log.e("AdminDashboard", "Error fetching username: " + error.getMessage());
                        }
                    });
        }
    }



    private void updateSelectedRequests(String newStatus) {
        List<JoinRequest> selectedRequests = adapter.getSelectedRequests();
        if (selectedRequests.isEmpty()) {
            Toast.makeText(this, "No requests selected", Toast.LENGTH_SHORT).show();
            return;
        }

        for (JoinRequest request : selectedRequests) {
            String userId = request.getUserId();
            String societyId = request.getSocietyId();

            DatabaseReference societyMembersRef = databaseRef.child("societies").child(societyId).child("members").child(userId);
            DatabaseReference joinRequestRef = databaseRef.child("joinRequests").child(request.getRequestId());
            DatabaseReference usersRef = databaseRef.child("Users").child(userId).child("name"); // FIXED: Fetch username from correct node

            if (newStatus.equals("approved")) {
                usersRef.addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        String username = snapshot.exists() ? snapshot.getValue(String.class) : "Unknown";

                        // Add user to "members" in the society
                        Map<String, Object> memberData = new HashMap<>();
                        memberData.put("username", username);
                        memberData.put("role", "member");

                        societyMembersRef.setValue(memberData);

                        // Remove join request after approval
                        joinRequestRef.removeValue();

                        Log.d("AdminDashboard", "User " + userId + " approved, added to society");
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Log.e("AdminDashboard", "Error fetching username: " + error.getMessage());
                    }
                });

            } else if (newStatus.equals("rejected")) {
                joinRequestRef.removeValue();
                usersRef.child("role").setValue("rejected");
                Log.d("AdminDashboard", "User " + userId + " request rejected.");
            }
        }

        joinRequests.removeAll(selectedRequests);
        adapter.notifyDataSetChanged();
        Toast.makeText(this, "Requests " + newStatus, Toast.LENGTH_SHORT).show();
    }
}

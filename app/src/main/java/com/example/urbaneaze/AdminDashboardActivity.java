package com.example.urbaneaze;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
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
import java.util.List;

public class AdminDashboardActivity extends AppCompatActivity {
    private RecyclerView joinRequestsRecyclerView;
    private Button approveSelectedButton, rejectSelectedButton;
    private DatabaseReference databaseRef;
    private String adminSocietyId;
    private List<JoinRequest> joinRequests = new ArrayList<>();
    private JoinRequestAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        joinRequestsRecyclerView = findViewById(R.id.joinRequestsRecyclerView);
        approveSelectedButton = findViewById(R.id.approveSelectedButton);
        rejectSelectedButton = findViewById(R.id.rejectSelectedButton);

        joinRequestsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new JoinRequestAdapter(joinRequests);
        joinRequestsRecyclerView.setAdapter(adapter);

        databaseRef = FirebaseDatabase.getInstance().getReference();
        String adminId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        // Get the society managed by this admin
        databaseRef.child("users").child(adminId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists() && snapshot.child("societyId").exists()) {
                    adminSocietyId = snapshot.child("societyId").getValue(String.class);
                    fetchJoinRequests();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(AdminDashboardActivity.this, "Error loading admin data", Toast.LENGTH_SHORT).show();
            }
        });

        approveSelectedButton.setOnClickListener(v -> updateSelectedRequests("approved"));
        rejectSelectedButton.setOnClickListener(v -> updateSelectedRequests("rejected"));
    }

    private void fetchJoinRequests() {
        databaseRef.child("joinRequests").orderByChild("status").equalTo("pending")
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        joinRequests.clear();
                        for (DataSnapshot requestSnapshot : snapshot.getChildren()) {
                            JoinRequest request = requestSnapshot.getValue(JoinRequest.class);
                            request.setRequestId(requestSnapshot.getKey());

                            if (request.getSocietyId().equals(adminSocietyId)) {
                                joinRequests.add(request);
                            }
                        }
                        adapter.notifyDataSetChanged();
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Toast.makeText(AdminDashboardActivity.this, "Error loading requests", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void updateSelectedRequests(String newStatus) {
        List<JoinRequest> selectedRequests = adapter.getSelectedRequests();
        if (selectedRequests.isEmpty()) {
            Toast.makeText(this, "No requests selected", Toast.LENGTH_SHORT).show();
            return;
        }

        DatabaseReference databaseRef = FirebaseDatabase.getInstance().getReference();
        for (JoinRequest request : selectedRequests) {
            databaseRef.child("joinRequests").child(request.getRequestId()).child("status").setValue(newStatus);

            if (newStatus.equals("approved")) {
                databaseRef.child("users").child(request.getUserId()).child("societyId").setValue(request.getSocietyId());
                databaseRef.child("users").child(request.getUserId()).child("role").setValue("member");
            }
        }
        Toast.makeText(this, "Requests " + newStatus, Toast.LENGTH_SHORT).show();
        fetchJoinRequests();  // Refresh list after updates
    }
}

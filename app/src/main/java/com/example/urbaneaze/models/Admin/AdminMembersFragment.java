package com.example.urbaneaze.models.Admin;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.urbaneaze.R;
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

public class AdminMembersFragment extends Fragment {
    private DatabaseReference databaseRef;
    private Button approveSelectedButton, rejectSelectedButton;
    private String adminSocietyCode;
    private RecyclerView joinRequestsRecyclerView, membersRecyclerView;
    private final List<JoinRequest> joinRequests = new ArrayList<>();
    private final List<JoinRequest> membersList = new ArrayList<>();
    private JoinRequestAdapter requestAdapter;
    private MemberAdapter membersAdapter;
    private FirebaseAuth mAuth;
    private LinearLayout pendingRequestsLayout, membersLayout;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_admin_members, container, false);

        // Initialize views
        joinRequestsRecyclerView = view.findViewById(R.id.joinRequestsRecyclerView);
        membersRecyclerView = view.findViewById(R.id.membersRecyclerView);
        pendingRequestsLayout = view.findViewById(R.id.pendingRequestsLayout);
        membersLayout = view.findViewById(R.id.membersLayout);
        approveSelectedButton = view.findViewById(R.id.approveSelectedButton);
        rejectSelectedButton = view.findViewById(R.id.rejectSelectedButton);

        // Initialize Firebase
        mAuth = FirebaseAuth.getInstance();
        databaseRef = FirebaseDatabase.getInstance().getReference();

        // Setup RecyclerViews
        joinRequestsRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        membersRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        requestAdapter = new JoinRequestAdapter(joinRequests);
        membersAdapter = new MemberAdapter(membersList);

        joinRequestsRecyclerView.setAdapter(requestAdapter);
        membersRecyclerView.setAdapter(membersAdapter);

        fetchAdminSocietyCode();

        approveSelectedButton.setOnClickListener(v -> updateSelectedRequests("approved"));
        rejectSelectedButton.setOnClickListener(v -> updateSelectedRequests("rejected"));

        return view;
    }

    private void fetchAdminSocietyCode() {
        databaseRef.child("Users").child(mAuth.getCurrentUser().getUid())
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (snapshot.exists() && snapshot.child("societyCode").exists()) {
                            adminSocietyCode = snapshot.child("societyCode").getValue(String.class);
                            fetchMembersAndRequests();
                            fetchJoinRequests();
                        } else {
                            Toast.makeText(getContext(), "Society code not found for admin", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Toast.makeText(getContext(), "Error loading admin data", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    @SuppressLint("NotifyDataSetChanged")
    private void fetchJoinRequests() {
        databaseRef.child("joinRequests").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                joinRequests.clear();

                if (snapshot.exists()) {
                    for (DataSnapshot requestSnapshot : snapshot.getChildren()) {
                        JoinRequest request = requestSnapshot.getValue(JoinRequest.class);

                        if (request != null && "pending".equalsIgnoreCase(request.getStatus()) &&
                                adminSocietyCode.equals(request.getSocietyId())) {

                            request.setRequestId(requestSnapshot.getKey());

                            // If username is missing, fetch from Users node
                            if (request.getUserName() == null || request.getUserName().isEmpty()) {
                                String userId = requestSnapshot.child("userId").getValue(String.class);
                                if (userId != null) {
                                    databaseRef.child("Users").child(userId).child("name")
                                            .addListenerForSingleValueEvent(new ValueEventListener() {
                                                @Override
                                                public void onDataChange(@NonNull DataSnapshot userSnapshot) {
                                                    if (userSnapshot.exists()) {
                                                        request.setUserName(userSnapshot.getValue(String.class));
                                                    }
                                                    joinRequests.add(request);
                                                    requestAdapter.notifyDataSetChanged();
                                                }

                                                @Override
                                                public void onCancelled(@NonNull DatabaseError error) {
                                                    Log.e("AdminDashboard", "Error fetching username: " + error.getMessage());
                                                }
                                            });
                                }
                            } else {
                                joinRequests.add(request);
                            }
                        }
                    }
                }

                // Show/hide pending requests section dynamically
                pendingRequestsLayout.setVisibility(joinRequests.isEmpty() ? View.GONE : View.VISIBLE);
                requestAdapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("AdminDashboard", "Error loading join requests: " + error.getMessage());
            }
        });
    }


    @SuppressLint("NotifyDataSetChanged")
    private void fetchMembersAndRequests() {
        databaseRef.child("societies").child(adminSocietyCode).child("members")
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        membersList.clear();

                        if (snapshot.exists()) {
                            for (DataSnapshot memberSnapshot : snapshot.getChildren()) {
                                JoinRequest member = new JoinRequest();
                                member.setUserId(memberSnapshot.getKey());
                                member.setUserName(memberSnapshot.child("username").getValue(String.class));
                                member.setRole(memberSnapshot.child("role").getValue(String.class)); // Fetch role
                                membersList.add(member);
                            }
                        }

                        membersLayout.setVisibility(View.VISIBLE);
                        membersAdapter.notifyDataSetChanged();
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Log.e("AdminDashboard", "Error loading members: " + error.getMessage());
                    }
                });
    }

    @SuppressLint("NotifyDataSetChanged")
    private void updateSelectedRequests(String newStatus) {
        List<JoinRequest> selectedRequests = requestAdapter.getSelectedRequests();

        if (selectedRequests.isEmpty()) {
            Toast.makeText(getContext(), "No requests selected", Toast.LENGTH_SHORT).show();
            return;
        }

        for (JoinRequest request : selectedRequests) {
            String userId = request.getUserId();
            String societyId = request.getSocietyId(); // Ensure this is not null
            String selectedRole = request.getRole(); // Get selected role

            if (userId == null || societyId == null) {
                Log.e("AdminDashboard", "updateSelectedRequests: userId or societyId is null for request " + request.getRequestId());
                continue; // Skip this request to prevent crashing
            }

            DatabaseReference societyMembersRef = databaseRef.child("societies").child(societyId).child("members").child(userId);
            DatabaseReference joinRequestRef = databaseRef.child("joinRequests").child(request.getRequestId());

            if ("approved".equals(newStatus)) {
                // Fetch username from Users/{userId} before storing
                databaseRef.child("Users").child(userId).child("name").addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        String username = snapshot.exists() ? snapshot.getValue(String.class) : "Unknown";

                        // Store in members with username and selected role
                        Map<String, Object> memberData = new HashMap<>();
                        memberData.put("username", username);
                        memberData.put("role", selectedRole); // Use selected role instead of hardcoded "member"

                        // Set the role as the status in join request
                        Map<String, Object> joinRequestUpdate = new HashMap<>();
                        joinRequestUpdate.put("status", "approved");
                        joinRequestRef.updateChildren(joinRequestUpdate);

                        // Add user to members with role
                        societyMembersRef.setValue(memberData) // Add user to members
                                .addOnSuccessListener(aVoid -> Log.d("AdminDashboard", "User added with role: " + selectedRole))
                                .addOnFailureListener(e -> Log.e("AdminDashboard", "Failed to add member: " + e.getMessage()));

                        // Remove from joinRequests after adding to members
                        joinRequestRef.removeValue();
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Log.e("AdminDashboard", "Failed to fetch username: " + error.getMessage());
                    }
                });
            } else if ("rejected".equals(newStatus)) {
                // Set the status to rejected in join request and remove it
                Map<String, Object> joinRequestUpdate = new HashMap<>();
                joinRequestUpdate.put("status", "rejected");
                joinRequestRef.updateChildren(joinRequestUpdate)
                        .addOnCompleteListener(task -> {
                            if (task.isSuccessful()) {
                                joinRequestRef.removeValue(); // Remove the request from the joinRequests node
                            }
                        });
            }
        }

        fetchMembersAndRequests(); // Refresh UI
        Toast.makeText(getContext(), "Requests " + newStatus, Toast.LENGTH_SHORT).show();
    }

}

package com.example.urbaneaze;

import android.content.Intent;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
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

public class AdminHomeFragment extends Fragment {
    private RecyclerView joinRequestsRecyclerView;
    private Button approveSelectedButton, rejectSelectedButton, logoutButton,btnAdminBook;
    private DatabaseReference databaseRef;
    private TextView societyName;
    private String adminSocietyCode;
    private List<JoinRequest> joinRequests = new ArrayList<>();
    private JoinRequestAdapter adapter;
    private FirebaseAuth mAuth;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_admin_home, container, false);

        // Initialize views
        joinRequestsRecyclerView = view.findViewById(R.id.joinRequestsRecyclerView);
        approveSelectedButton = view.findViewById(R.id.approveSelectedButton);
        rejectSelectedButton = view.findViewById(R.id.rejectSelectedButton);
        logoutButton = view.findViewById(R.id.logoutButton);
        societyName = view.findViewById(R.id.societyNameText);
        btnAdminBook = view.findViewById(R.id.btnAdminBook);


        btnAdminBook.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), FacilityBookingActivity.class);
            startActivity(intent);
        });



        // Initialize Firebase
        mAuth = FirebaseAuth.getInstance();
        databaseRef = FirebaseDatabase.getInstance().getReference();

        // Setup RecyclerView
        joinRequestsRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new JoinRequestAdapter(getContext(), joinRequests);
        joinRequestsRecyclerView.setAdapter(adapter);

        fetchAdminSocietyCode();

        approveSelectedButton.setOnClickListener(v -> updateSelectedRequests("approved"));
        rejectSelectedButton.setOnClickListener(v -> updateSelectedRequests("rejected"));

        logoutButton.setOnClickListener(v -> {
            mAuth.signOut();
            Toast.makeText(getContext(), "Logged Out Successfully", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(getActivity(), LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            requireActivity().finish();
        });

        return view;
    }

    private void fetchAdminSocietyCode() {
        String currentUserId = mAuth.getCurrentUser() != null ? mAuth.getCurrentUser().getUid() : null;

        if (currentUserId == null) {
            Toast.makeText(getContext(), "User not authenticated", Toast.LENGTH_SHORT).show();
            return;
        }

        databaseRef.child("Users").child(currentUserId)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (snapshot.exists() && snapshot.child("societyCode").exists()) {
                            adminSocietyCode = snapshot.child("societyCode").getValue(String.class);

                            if (adminSocietyCode != null && !adminSocietyCode.trim().isEmpty()) {
                                Log.d("AdminDashboard", "Fetched adminSocietyCode: " + adminSocietyCode);
                                fetchSocietyName(adminSocietyCode);
                                fetchJoinRequests();
                            } else {
                                Log.d("AdminDashboard", "adminSocietyCode is null or empty.");
                                Toast.makeText(getContext(), "Society code is empty for admin", Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            Toast.makeText(getContext(), "Society code not found for admin", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Toast.makeText(getContext(), "Error loading admin data", Toast.LENGTH_SHORT).show();
                        Log.e("AdminDashboard", "Firebase error: " + error.getMessage());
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
                        Toast.makeText(getContext(), "Error fetching society name", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void fetchJoinRequests() {
        if (adminSocietyCode == null) {
            Log.e("AdminDashboard", "fetchJoinRequests: adminSocietyCode is null");
            return;
        }

        databaseRef.child("joinRequests").orderByChild("status").equalTo("pending")
                .addListenerForSingleValueEvent(new ValueEventListener() {  // Change this to addValueEventListener if you want real-time updates
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        joinRequests.clear();
                        List<JoinRequest> tempRequests = new ArrayList<>();

                        Log.d("AdminDashboard", "Join requests count: " + snapshot.getChildrenCount());

                        for (DataSnapshot requestSnapshot : snapshot.getChildren()) {
                            JoinRequest request = requestSnapshot.getValue(JoinRequest.class);
                            if (request != null) {
                                request.setRequestId(requestSnapshot.getKey());
                                Log.d("AdminDashboard", "Request ID: " + request.getRequestId() + " Society ID: " + request.getSocietyId());

                                if (request.getSocietyId() != null && request.getSocietyId().equals(adminSocietyCode)) {
                                    tempRequests.add(request);
                                }
                            }
                        }

                        if (tempRequests.isEmpty()) {
                            Log.d("AdminDashboard", "No pending requests found for society: " + adminSocietyCode);
                            Toast.makeText(getContext(), "No pending requests found", Toast.LENGTH_SHORT).show();
                        } else {
                            fetchUsernames(tempRequests);
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Log.e("AdminDashboard", "Error loading requests: " + error.getMessage());
                        Toast.makeText(getContext(), "Error loading requests", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void fetchUsernames(List<JoinRequest> requests) {
        final int[] completedRequests = {0};

        for (JoinRequest request : requests) {
            databaseRef.child("Users").child(request.getUserId())
                    .addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot snapshot) {
                            if (snapshot.exists()) {
                                request.setUserName(snapshot.child("name").getValue(String.class));
                                request.setRole(snapshot.child("role").getValue(String.class));  // Fetch role
                            } else {
                                request.setUserName("Unknown");
                                request.setRole("member"); // Default role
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
                            Log.e("AdminDashboard", "Error fetching user data: " + error.getMessage());
                        }
                    });
        }
    }


    private void updateSelectedRequests(String newStatus) {
        List<JoinRequest> selectedRequests = adapter.getSelectedRequests();
        if (selectedRequests.isEmpty()) {
            Toast.makeText(getContext(), "No requests selected", Toast.LENGTH_SHORT).show();
            return;
        }

        for (JoinRequest request : selectedRequests) {
            String userId = request.getUserId();
            String societyId = request.getSocietyId();
            String selectedRole = request.getRole() != null ? request.getRole() : "member";

            DatabaseReference societyMembersRef = databaseRef.child("societies").child(societyId).child("members").child(userId);
            DatabaseReference joinRequestRef = databaseRef.child("joinRequests").child(request.getRequestId());
            DatabaseReference userRef = databaseRef.child("Users").child(userId);

            if (newStatus.equals("approved")) {
                Map<String, Object> memberData = new HashMap<>();
                memberData.put("username", request.getUserName());
                memberData.put("role", selectedRole);

                societyMembersRef.setValue(memberData);
                userRef.child("role").setValue(selectedRole);  // Save role in Users
                userRef.child("societyCode").setValue(societyId);  // Set society code
                joinRequestRef.removeValue();
            } else if (newStatus.equals("rejected")) {
                joinRequestRef.removeValue();
            }
        }

        joinRequests.removeAll(selectedRequests);
        adapter.notifyDataSetChanged();
        Toast.makeText(getContext(), "Requests " + newStatus, Toast.LENGTH_SHORT).show();
    }

}

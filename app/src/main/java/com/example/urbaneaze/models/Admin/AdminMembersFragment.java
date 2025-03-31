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

        requestAdapter = new JoinRequestAdapter(joinRequests);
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
                                adminSocietyCode.equals(request.getSocietyCode())) {
                            request.setRequestId(requestSnapshot.getKey());
                            joinRequests.add(request);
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
                                member.setRole(memberSnapshot.child("role").getValue(String.class)); // ✅ Corrected
                                member.setFlatNumber(memberSnapshot.child("flatNumber").getValue(String.class)); // FIXED: Fetch flat number

                                // Debugging to check if flat number is retrieved
                                Log.d("AdminDashboard", "Member: " + member.getUserName() + ", Flat: " + member.getFlatNumber());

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
            String societyId = request.getSocietyCode();

            if (userId == null || societyId == null) {
                Log.e("AdminDashboard", "updateSelectedRequests: userId or societyId is null for request " + request.getRequestId());
                continue;
            }

            DatabaseReference societyMembersRef = databaseRef.child("societies").child(societyId).child("members").child(userId);
            DatabaseReference joinRequestRef = databaseRef.child("joinRequests").child(request.getRequestId());
            DatabaseReference userRef = databaseRef.child("Users").child(userId); // Reference to users node
            DatabaseReference flatsRef = databaseRef.child("societies").child(societyId).child("flats"); // Reference to flats section

            if ("approved".equals(newStatus)) {
                // Add the member to the society members
                Map<String, Object> memberData = new HashMap<>();
                memberData.put("username", request.getUserName());
                memberData.put("role", request.getRole()); // Use the role from the request
                memberData.put("flatNumber", request.getFlatNumber());

                societyMembersRef.setValue(memberData); // Add user to members

                // Save the flat number and userId under flats
                String flatNumber = request.getFlatNumber();
                if (flatNumber != null) {
                    flatsRef.child(flatNumber + ":" + request.getUserName()).setValue(true); // Add flat number and user ID to flats section
                }

                // Update the user's role in the Users node
                Map<String, Object> userRoleData = new HashMap<>();
                userRoleData.put("role", request.getRole()); // Add the role to the user's data
                userRef.updateChildren(userRoleData); // Update role in the user's data

                joinRequestRef.removeValue(); // Remove from join requests
            } else if ("rejected".equals(newStatus)) {
                joinRequestRef.removeValue(); // Just remove from requests
            }
        }

        fetchMembersAndRequests(); // Refresh data after update
        Toast.makeText(getContext(), "Requests " + newStatus, Toast.LENGTH_SHORT).show();
    }



}

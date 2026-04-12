package com.example.urbaneaze.models.Admin;

import static android.content.Context.MODE_PRIVATE;

import android.annotation.SuppressLint;
import android.content.SharedPreferences;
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
    // ✅ BUG-18 fix: hold listener references so we can remove them in onDestroyView
    private ValueEventListener joinRequestsListener;
    private ValueEventListener membersListener;
    private DatabaseReference joinRequestsRef;
    private DatabaseReference membersRef;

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

        SharedPreferences sharedPreferences = requireActivity().getSharedPreferences("UserSession", MODE_PRIVATE);

        String societyCode = sharedPreferences.getString("societyCode", null);
        String role = sharedPreferences.getString("role", null);

        if (societyCode != null && role != null) {
            // Use societyCode and role here
            Log.d("SharedPrefs", "Society Code: " + societyCode + ", Role: " + role);
        } else {
            // Handle case when data is missing
            Toast.makeText(getContext(), "User session info not found", Toast.LENGTH_SHORT).show();
        }


        requestAdapter = new JoinRequestAdapter(joinRequests);
        membersAdapter = new MemberAdapter(getContext(), membersList, role, societyCode);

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
        joinRequestsRef = databaseRef.child("joinRequests");
        joinRequestsListener = new ValueEventListener() {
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

                pendingRequestsLayout.setVisibility(joinRequests.isEmpty() ? View.GONE : View.VISIBLE);
                requestAdapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("AdminDashboard", "Error loading join requests: " + error.getMessage());
            }
        };
        joinRequestsRef.addValueEventListener(joinRequestsListener);
    }

    @SuppressLint("NotifyDataSetChanged")
    private void fetchMembersAndRequests() {
        // ✅ BUG-18 fix: store ref + listener so onDestroyView can remove them
        membersRef = databaseRef.child("societies").child(adminSocietyCode).child("members");
        membersListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                membersList.clear();

                if (snapshot.exists()) {
                    for (DataSnapshot memberSnapshot : snapshot.getChildren()) {
                        JoinRequest member = new JoinRequest();
                        member.setUserId(memberSnapshot.getKey());
                        member.setUserName(memberSnapshot.child("username").getValue(String.class));
                        member.setRole(memberSnapshot.child("role").getValue(String.class));
                        member.setFlatNumber(memberSnapshot.child("flatNumber").getValue(String.class));

                        Log.d("AdminDashboard", "Member: " + member.getUserName() + ", Flat: " + member.getFlatNumber());

                        membersList.add(member);
                    }
                }

                membersLayout.setVisibility(View.VISIBLE);
                if (membersAdapter != null) {
                    membersAdapter.notifyDataSetChanged();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("AdminDashboard", "Error loading members: " + error.getMessage());
            }
        };
        membersRef.addValueEventListener(membersListener);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        // ✅ BUG-18 fix: remove persistent listeners to prevent memory leaks
        if (joinRequestsRef != null && joinRequestsListener != null) {
            joinRequestsRef.removeEventListener(joinRequestsListener);
        }
        if (membersRef != null && membersListener != null) {
            membersRef.removeEventListener(membersListener);
        }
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
                Log.e("AdminDashboard", "userId or societyId is null for request " + request.getRequestId());
                continue;
            }

            // Determine role
            String flatNumber = request.getFlatNumber();
            boolean isWatchman = (flatNumber == null || flatNumber.isEmpty());
            String role = isWatchman ? "watchman" : "member";
            request.setRole(role); // For UI display

            DatabaseReference societyMembersRef = databaseRef.child("societies").child(societyId).child("members").child(userId);
            DatabaseReference joinRequestRef = databaseRef.child("joinRequests").child(request.getRequestId());
            DatabaseReference userRef = databaseRef.child("Users").child(userId);
            DatabaseReference flatsRef = databaseRef.child("societies").child(societyId).child("flats");

            if ("approved".equals(newStatus)) {
                // Build member data map
                Map<String, Object> memberData = new HashMap<>();
                memberData.put("username", request.getUserName());
                memberData.put("role", role);
                if (!isWatchman) {
                    memberData.put("flatNumber", flatNumber);
                }

                societyMembersRef.setValue(memberData);

                // Only update flats node if flatNumber exists
                if (!isWatchman && request.getUserName() != null) {
                    flatsRef.child(flatNumber).setValue(request.getUserName());
                }

                // Build user data map
                Map<String, Object> userDataUpdates = new HashMap<>();
                userDataUpdates.put("role", role);
                userDataUpdates.put("name", request.getUserName());
                if (!isWatchman) {
                    userDataUpdates.put("flatNumber", flatNumber);
                } else {
                    // Ensure flatNumber is removed if it existed earlier
                    userDataUpdates.put("flatNumber", "Watchman");
                }

                userRef.updateChildren(userDataUpdates)
                        .addOnSuccessListener(aVoid -> Log.d("AdminDashboard", "User role updated"))
                        .addOnFailureListener(e -> Log.e("AdminDashboard", "Failed to update user role", e));

                joinRequestRef.removeValue();
            } else if ("rejected".equals(newStatus)) {
                joinRequestRef.removeValue();
            }
        }

        fetchMembersAndRequests();
        Toast.makeText(getContext(), "Requests " + newStatus, Toast.LENGTH_SHORT).show();
    }


}

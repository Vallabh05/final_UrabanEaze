package com.example.urbaneaze.models.Admin;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.urbaneaze.R;
import com.example.urbaneaze.models.Common.AnnouncementsActivity;
import com.example.urbaneaze.models.Common.FacilityBookingActivity;
import com.example.urbaneaze.models.Common.ViewFacilityBookingsActivity;
import com.example.urbaneaze.models.Login.LoginActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AdminDashboardActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);

        // Load the default fragment
        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.frame_container, new AdminHomeFragment()) // Ensure fragment_container exists in your layout
                    .commit();
        }

        bottomNavigationView.setOnNavigationItemSelectedListener(new BottomNavigationView.OnNavigationItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                Fragment selectedFragment = null;

                if (item.getItemId() == R.id.nav_home) {
                    selectedFragment = new AdminHomeFragment();
                } else if (item.getItemId() == R.id.nav_announcements) {
                    selectedFragment = new AdminAnnouncementFragment();
                } else if (item.getItemId() == R.id.nav_members) {
                    selectedFragment = new AdminMembersFragment();
                } else if (item.getItemId() == R.id.nav_profile) {
                    selectedFragment = new AdminProfileFragment();
                }

                if (selectedFragment != null) {
                    getSupportFragmentManager().beginTransaction()
                            .replace(R.id.frame_container, selectedFragment)
                            .commit();
                    return true;
                }
                return false;
            }
        });

    }

    public static class AdminHomeFragment extends Fragment {
        private DatabaseReference databaseRef;
        private TextView societyName;
        private String adminSocietyCode;

        private ImageButton btnBook,btnViewFacilities;
        private final List<JoinRequest> joinRequests = new ArrayList<>();
        private JoinRequestAdapter adapter;
        private FirebaseAuth mAuth;

        @Nullable
        @Override
        public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
            View view = inflater.inflate(R.layout.fragment_admin_home, container, false);

            // Initialize views
            RecyclerView joinRequestsRecyclerView = view.findViewById(R.id.joinRequestsRecyclerView);
            joinRequestsRecyclerView.setContentDescription("List of join requests"); // Added this line

            Button approveSelectedButton = view.findViewById(R.id.approveSelectedButton);
            Button rejectSelectedButton = view.findViewById(R.id.rejectSelectedButton);
            Button logoutButton = view.findViewById(R.id.logoutButton);
            societyName = view.findViewById(R.id.societyNameText);
            btnBook = view.findViewById(R.id.btnAdminBook);
            btnViewFacilities=view.findViewById(R.id.btnViewFacilities);
            // Initialize Firebase
            mAuth = FirebaseAuth.getInstance();
            databaseRef = FirebaseDatabase.getInstance().getReference();

            // Setup RecyclerView
            joinRequestsRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
            adapter = new JoinRequestAdapter(joinRequests);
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

            btnBook.setOnClickListener(view1 -> {
                Intent intent = new Intent(getActivity(), FacilityBookingActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                requireActivity().finish();
            });

            btnViewFacilities.setOnClickListener(view1 -> {
                Intent intent = new Intent(getActivity(), ViewFacilityBookingsActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                requireActivity().finish();
            });

            return view;
        }


        private void fetchAdminSocietyCode() {
            databaseRef.child("Users").child(mAuth.getCurrentUser().getUid())
                    .addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot snapshot) {
                            if (snapshot.exists() && snapshot.child("societyCode").exists()) {
                                adminSocietyCode = snapshot.child("societyCode").getValue(String.class);
                                fetchSocietyName(adminSocietyCode);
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

        private void fetchSocietyName(String societyCode) {
            databaseRef.child("societies").child(societyCode).child("societyName")
                    .get()
                    .addOnSuccessListener(snapshot -> {
                        if (snapshot.exists()) {
                            societyName.setText(snapshot.getValue(String.class));
                        } else {
                            societyName.setText("Society Name Not Found");
                        }
                    })
                    .addOnFailureListener(error -> Toast.makeText(getContext(), "Error fetching society name", Toast.LENGTH_SHORT).show());
        }

        @SuppressLint("NotifyDataSetChanged")
        private void fetchJoinRequests() {
            if (adminSocietyCode == null || adminSocietyCode.isEmpty()) {
                Log.e("AdminDashboard", "fetchJoinRequests: adminSocietyCode is null or empty");
                return;
            }

            databaseRef.child("joinRequests").get().addOnSuccessListener(snapshot -> {
                joinRequests.clear();
                List<JoinRequest> tempRequests = new ArrayList<>();

                if (!snapshot.exists()) {
                    Log.d("AdminDashboard", "No join requests found in the database.");
                    Toast.makeText(getContext(), "No join requests found", Toast.LENGTH_SHORT).show();
                    adapter.notifyDataSetChanged();
                    return;
                }

                for (DataSnapshot requestSnapshot : snapshot.getChildren()) {
                    JoinRequest request = requestSnapshot.getValue(JoinRequest.class);

                    if (request != null && "pending".equalsIgnoreCase(request.getStatus()) &&
                            adminSocietyCode.equals(request.getSocietyCode())) {

                        request.setRequestId(requestSnapshot.getKey());
                        tempRequests.add(request);
                    }
                }

                if (tempRequests.isEmpty()) {
                    Toast.makeText(getContext(), "No pending requests for your society", Toast.LENGTH_SHORT).show();
                } else {
                    fetchUsernames(tempRequests);
                }

            }).addOnFailureListener(e -> {
                Log.e("AdminDashboard", "Error loading requests: " + e.getMessage());
                Toast.makeText(getContext(), "Failed to load requests", Toast.LENGTH_SHORT).show();
            });
        }

        @SuppressLint("NotifyDataSetChanged")
        private void fetchUsernames(List<JoinRequest> requests) {
            final int[] completed = {0};

            for (JoinRequest request : requests) {
                databaseRef.child("Users").child(request.getUserId()).child("name")
                        .get()
                        .addOnSuccessListener(snapshot -> {
                            if (snapshot.exists()) {
                                request.setUserName(snapshot.getValue(String.class));
                            } else {
                                request.setUserName("Unknown");
                            }

                            completed[0]++;
                            if (completed[0] == requests.size()) {
                                joinRequests.clear();
                                joinRequests.addAll(requests);
                                adapter.notifyDataSetChanged();
                                Log.d("AdminDashboard", "Usernames fetched and adapter updated.");
                            }
                        })
                        .addOnFailureListener(e -> {
                            Log.e("AdminDashboard", "Error fetching username: " + e.getMessage());
                            completed[0]++;
                            if (completed[0] == requests.size()) {
                                joinRequests.clear();
                                joinRequests.addAll(requests);
                                adapter.notifyDataSetChanged();
                            }
                        });
            }
        }



        @SuppressLint("NotifyDataSetChanged")
        private void updateSelectedRequests(String newStatus) {
            List<JoinRequest> selectedRequests = adapter.getSelectedRequests();
            if (selectedRequests.isEmpty()) {
                Toast.makeText(getContext(), "No requests selected", Toast.LENGTH_SHORT).show();
                return;
            }

            for (JoinRequest request : selectedRequests) {
                String userId = request.getUserId();
                String societyId = request.getSocietyCode();

                DatabaseReference societyMembersRef = databaseRef.child("societies").child(societyId).child("members").child(userId);
                DatabaseReference joinRequestRef = databaseRef.child("joinRequests").child(request.getRequestId());

                Map<String, Object> memberData = new HashMap<>();
                memberData.put("username", request.getUserName());
                memberData.put("role", "member");

                if ("approved".equals(newStatus)) {
                    societyMembersRef.setValue(memberData);
                    joinRequestRef.removeValue();
                } else if ("rejected".equals(newStatus)) {
                    joinRequestRef.removeValue();
                }
            }

            joinRequests.removeAll(selectedRequests);
            adapter.notifyDataSetChanged();
            Toast.makeText(getContext(), "Requests " + newStatus, Toast.LENGTH_SHORT).show();
        }

        public void BookAminity(View view) {
        }
    }
}

package com.example.urbaneaze.models.Common;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.urbaneaze.R;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class VisitorRequestsFragment extends Fragment {

    private static final String TAG = "VisitorRequestsFragment";

    private RecyclerView visitorRecyclerView;
    private TextView noRequestsText;
    private DatabaseReference databaseRef;
    private String societyCode;
    private List<VisitorRequest> visitorRequests = new ArrayList<>();
    private VisitorAdapter visitorAdapter;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        databaseRef = FirebaseDatabase.getInstance().getReference();

        // Load societyCode from SharedPreferences
        societyCode = getSharedPref("societyCode");
        Log.d(TAG, "Retrieved Society Code: " + societyCode);
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_visitor_requests, container, false);

        // ✅ Fixed: initialize visitorRecyclerView properly
        visitorRecyclerView = view.findViewById(R.id.visitorRecyclerView);
        noRequestsText = view.findViewById(R.id.noRequestsText);

        if (visitorRecyclerView != null) {
            visitorRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
            visitorAdapter = new VisitorAdapter(requireContext(), visitorRequests, new VisitorAdapter.VisitorRequestListener() {
                @Override
                public void removeVisitorFromList(VisitorRequest visitor) {
                    removeVisitorRequest(visitor); // ✅ Correct method call
                }
            });            visitorRecyclerView.setAdapter(visitorAdapter);
            visitorRecyclerView.setContentDescription("Visitor Requests");
        } else {
            Log.e(TAG, "visitorRecyclerView is NULL. Check layout file ID.");
        }

        fetchUserFlatNumber();
        return view;
    }
    private void removeVisitorRequest(VisitorRequest visitor) {
        if (visitor != null) {
            int index = visitorRequests.indexOf(visitor);
            if (index != -1) {
                // ✅ Remove from Firebase
                databaseRef.child("societies").child(societyCode).child("visitorRequests")
                        .child(visitor.getRequestId()) // assuming VisitorRequest has a requestId
                        .removeValue()
                        .addOnSuccessListener(aVoid -> {
                            Log.d(TAG, "Visitor request removed from Firebase: " + visitor.getName());
                            visitorRequests.remove(index);
                            visitorAdapter.notifyItemRemoved(index);
                            updateUI();
                        })
                        .addOnFailureListener(e -> {
                            Log.e(TAG, "Failed to remove visitor request from Firebase", e);
                        });
            } else {
                Log.w(TAG, "Visitor not found in list");
            }
        }
    }



    private void fetchUserFlatNumber() {
        if (societyCode == null || societyCode.isEmpty()) {
            Toast.makeText(getContext(), "Error: Society code missing.", Toast.LENGTH_SHORT).show();
            return;
        }

        String userId = getSharedPref("userId");
        Log.d(TAG, "Retrieved User ID: " + userId);

        if (userId == null || userId.isEmpty()) {
            Log.e(TAG, "User ID is missing.");
            return;
        }

        societyCode = societyCode.trim();
        userId = userId.trim();

        Log.d(TAG, "Fetching flat number from path: societies/" + societyCode + "/members/" + userId);

        databaseRef.child("societies").child(societyCode).child("members").child(userId).child("flatNumber")
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (snapshot.exists()) {
                            String userFlatNumber = snapshot.getValue(String.class);
                            Log.d(TAG, "User's Flat Number: " + userFlatNumber);
                            fetchVisitorRequests(userFlatNumber);
                        } else {
                            Log.e(TAG, "User flat number not found.");
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Log.e(TAG, "Error fetching flat number", error.toException());
                    }
                });
    }

    private void fetchVisitorRequests(String userFlatNumber) {
        Log.d(TAG, "Fetching visitor requests for Flat: " + userFlatNumber);

        databaseRef.child("societies").child(societyCode).child("visitorRequests")
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        visitorRequests.clear();

                        for (DataSnapshot requestSnapshot : snapshot.getChildren()) {
                            String flat = requestSnapshot.child("flat").getValue(String.class);
                            String status = requestSnapshot.child("status").getValue(String.class);

                            if (flat == null || status == null) {
                                Log.w(TAG, "Skipping null flat/status entry");
                                continue;
                            }
                            if ("Pending".equalsIgnoreCase(status) && userFlatNumber.equals(flat)) {
                                VisitorRequest request = requestSnapshot.getValue(VisitorRequest.class);
                                if (request != null) {
                                    request.setRequestId(requestSnapshot.getKey());
                                    visitorRequests.add(request);
                                    Log.d(TAG, "✔ Added visitor: " + request.getName());
                                }
                            }

                        }

                        visitorAdapter.notifyDataSetChanged();
                        updateUI();
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Log.e(TAG, "Error fetching visitor requests", error.toException());
                    }
                });
    }

    private void updateUI() {
        if (visitorRequests.isEmpty()) {
            visitorRecyclerView.setVisibility(View.GONE);
            noRequestsText.setVisibility(View.VISIBLE);
        } else {
            visitorRecyclerView.setVisibility(View.VISIBLE);
            noRequestsText.setVisibility(View.GONE);
        }
    }

    private String getSharedPref(String key) {
        SharedPreferences prefs = requireActivity().getSharedPreferences("UserSession", getContext().MODE_PRIVATE);
        return prefs.getString(key, "");
    }
}

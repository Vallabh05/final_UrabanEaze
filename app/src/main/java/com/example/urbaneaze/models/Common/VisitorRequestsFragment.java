package com.example.urbaneaze.models.Common;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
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
    private DatabaseReference databaseRef;
    private String societyCode;
    private List<VisitorRequest> visitorRequests = new ArrayList<>();
    private VisitorAdapter visitorAdapter;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        databaseRef = FirebaseDatabase.getInstance().getReference();

        // Retrieve societyCode from SharedPreferences
        SharedPreferences sharedPreferences = requireActivity().getSharedPreferences("UserSession", getContext().MODE_PRIVATE);
        societyCode = sharedPreferences.getString("societyCode", "");

        Log.d(TAG, "Retrieved Society Code: " + societyCode); // Debug log

        if (societyCode == null || societyCode.isEmpty()) {
            Log.e(TAG, "Society code is missing.");
        }
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_visitor_requests, container, false);

        visitorRecyclerView = view.findViewById(R.id.visitorRecyclerView);
        visitorRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        visitorAdapter = new VisitorAdapter(requireContext(), visitorRequests);
        visitorRecyclerView.setAdapter(visitorAdapter);

        fetchUserFlatNumber();

        return view;
    }

    private void fetchUserFlatNumber() {
        if (societyCode == null || societyCode.isEmpty()) {
            Toast.makeText(getContext(), "Error: Society code missing.", Toast.LENGTH_SHORT).show();
            return;
        }

        // Retrieve userId from SharedPreferences
        SharedPreferences sharedPreferences = requireActivity().getSharedPreferences("UserSession", getContext().MODE_PRIVATE);
        String userId = sharedPreferences.getString("userId", "");

        Log.d(TAG, "Retrieved User ID: " + userId); // Debug log

        if (userId == null || userId.isEmpty()) {
            Log.e(TAG, "User ID is missing.");
            return;
        }

        // Fetch user's flat number from Firebase
        databaseRef.child("societies").child(societyCode).child("members").child(userId).child("flatNumber")
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        Log.d(TAG, "User Flat Number Snapshot: " + snapshot.getValue()); // Debug log

                        if (snapshot.exists()) {
                            String userFlatNumber = snapshot.getValue(String.class);
                            if (userFlatNumber != null) {
                                Log.d(TAG, "User's Flat Number: " + userFlatNumber);
                                fetchVisitorRequests(userFlatNumber);
                            } else {
                                Log.e(TAG, "Flat number not found for user.");
                            }
                        } else {
                            Log.e(TAG, "User data not found.");
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Log.e(TAG, "Error fetching user flat number", error.toException());
                    }
                });
    }

    private void fetchVisitorRequests(String userFlatNumber) {
        Log.d(TAG, "Fetching visitor requests for Flat: " + userFlatNumber);

        databaseRef.child("societies").child(societyCode).child("visitorRequests")
                .orderByChild("status").equalTo("pending") // Fetch only pending requests
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        Log.d(TAG, "Visitor Requests Snapshot: " + snapshot.getValue()); // Log full snapshot

                        visitorRequests.clear();

                        for (DataSnapshot requestSnapshot : snapshot.getChildren()) {
                            VisitorRequest request = requestSnapshot.getValue(VisitorRequest.class);

                            if (request != null && request.getFlat() != null && request.getFlat().startsWith(userFlatNumber)) {
                                Log.d(TAG, "Adding Visitor: " + request.getName() + ", Flat: " + request.getFlat());
                                visitorRequests.add(request);
                            } else {
                                Log.d(TAG, "Skipping Visitor: " + (request != null ? request.getFlat() : "null"));
                            }
                        }

                        visitorAdapter.notifyDataSetChanged();
                        Log.d(TAG, "Total Visitor Requests Loaded: " + visitorRequests.size());
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Log.e(TAG, "Error fetching visitor requests", error.toException());
                    }
                });
    }

}

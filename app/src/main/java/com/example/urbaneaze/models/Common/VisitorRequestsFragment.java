package com.example.urbaneaze.models.Common;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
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

        if (societyCode == null || societyCode.isEmpty()) {
            Log.e(TAG, "Society code is missing.");
        }
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_visitor_requests, container, false);

        visitorRecyclerView = view.findViewById(R.id.visitorRecyclerView);
        visitorRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        visitorAdapter = new VisitorAdapter(visitorRequests);
        visitorRecyclerView.setAdapter(visitorAdapter);

        fetchVisitorRequests();

        return view;
    }

    private void fetchVisitorRequests() {
        if (societyCode == null || societyCode.isEmpty()) {
            Toast.makeText(getContext(), "Error: Society code missing.", Toast.LENGTH_SHORT).show();
            return;
        }

        databaseRef.child("societies").child(societyCode).child("visitor_requests")
                .orderByChild("status").equalTo("pending") // Fetch only pending requests
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        visitorRequests.clear();
                        for (DataSnapshot requestSnapshot : snapshot.getChildren()) {
                            VisitorRequest request = requestSnapshot.getValue(VisitorRequest.class);
                            request.requestId = requestSnapshot.getKey();
                            visitorRequests.add(request);
                        }
                        visitorAdapter.notifyDataSetChanged();
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Log.e(TAG, "Error fetching visitor requests", error.toException());
                    }
                });
    }

    public static class VisitorRequest {
        public String requestId, visitorName, visitorPhone, purpose, flatNumber, imageUrl, status, requestedBy, requestedAt;

        public VisitorRequest() {}

        public VisitorRequest(String requestId, String visitorName, String visitorPhone, String purpose,
                              String flatNumber, String imageUrl, String status, String requestedBy, String requestedAt) {
            this.requestId = requestId;
            this.visitorName = visitorName;
            this.visitorPhone = visitorPhone;
            this.purpose = purpose;
            this.flatNumber = flatNumber;
            this.imageUrl = imageUrl;
            this.status = status;
            this.requestedBy = requestedBy;
            this.requestedAt = requestedAt;
        }
    }
}

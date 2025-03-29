package com.example.urbaneaze.models.Common;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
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

        if (userId == null || userId.isEmpty()) {
            Log.e(TAG, "User ID is missing.");
            return;
        }

        // Fetch user's flat number from Firebase
        databaseRef.child("societies").child(societyCode).child("users").child(userId).child("flatNumber")
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (snapshot.exists()) {
                            String userFlatNumber = snapshot.getValue(String.class);
                            if (userFlatNumber != null) {
                                fetchVisitorRequests(userFlatNumber);
                            } else {
                                Log.e(TAG, "Flat number not found for user.");
                            }
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Log.e(TAG, "Error fetching user flat number", error.toException());
                    }
                });
    }

    private void fetchVisitorRequests(String userFlatNumber) {
        databaseRef.child("societies").child(societyCode).child("visitor_requests")
                .orderByChild("status").equalTo("pending") // Fetch only pending requests
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        visitorRequests.clear();
                        for (DataSnapshot requestSnapshot : snapshot.getChildren()) {
                            VisitorRequest request = requestSnapshot.getValue(VisitorRequest.class);
                            if (request != null && request.flatNumber.equals(userFlatNumber)) {
                                request.requestId = requestSnapshot.getKey();
                                visitorRequests.add(request);
                            }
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

    public class VisitorAdapter extends RecyclerView.Adapter<VisitorAdapter.VisitorViewHolder> {
        private List<VisitorRequest> visitorRequests;

        public VisitorAdapter(List<VisitorRequest> visitorRequests) {
            this.visitorRequests = visitorRequests;
        }

        @NonNull
        @Override
        public VisitorViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_visitor_request, parent, false);
            return new VisitorViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull VisitorViewHolder holder, int position) {
            VisitorRequest request = visitorRequests.get(position);
            holder.visitorName.setText(request.visitorName);
            holder.visitorPhone.setText(request.visitorPhone);
            holder.purpose.setText(request.purpose);
            holder.flatNumber.setText("Flat: " + request.flatNumber);

            Glide.with(holder.itemView.getContext())
                    .load(request.imageUrl)
                    .placeholder(R.drawable.ic_urban_logo)
                    .into(holder.visitorImage);
        }

        @Override
        public int getItemCount() {
            return visitorRequests.size();
        }

        public class VisitorViewHolder extends RecyclerView.ViewHolder {
            TextView visitorName, visitorPhone, purpose, flatNumber;
            ImageView visitorImage;

            public VisitorViewHolder(@NonNull View itemView) {
                super(itemView);
                visitorName = itemView.findViewById(R.id.visitorName);
                visitorPhone = itemView.findViewById(R.id.visitorPhone);
                purpose = itemView.findViewById(R.id.visitorPurpose);
                flatNumber = itemView.findViewById(R.id.visitorFlat);
                visitorImage = itemView.findViewById(R.id.visitorImage);
            }
        }
    }
}

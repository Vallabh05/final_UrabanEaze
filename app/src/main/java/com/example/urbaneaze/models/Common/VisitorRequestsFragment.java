package com.example.urbaneaze.models.Common;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.*;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.urbaneaze.R;
import com.google.firebase.database.*;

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
    // ✅ BUG-19 fix: store listener + ref to remove in onDestroyView
    private ValueEventListener visitorLogsListener;
    private DatabaseReference visitorLogsRef;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        databaseRef = FirebaseDatabase.getInstance().getReference();
        societyCode = getSharedPref("societyCode");
        Log.d(TAG, "Retrieved Society Code: " + societyCode);
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_visitor_requests, container, false);

        visitorRecyclerView = view.findViewById(R.id.visitorRecyclerView);
        noRequestsText = view.findViewById(R.id.noRequestsText);

        if (visitorRecyclerView != null) {
            visitorRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
            visitorAdapter = new VisitorAdapter(requireContext(), visitorRequests, visitor -> {
                // optional: handle remove if needed
            });
            visitorRecyclerView.setAdapter(visitorAdapter);
        }

        fetchUserFlatNumber();
        return view;
    }

    private void fetchUserFlatNumber() {
        if (societyCode == null || societyCode.isEmpty()) {
            Toast.makeText(getContext(), "Error: Society code missing.", Toast.LENGTH_SHORT).show();
            return;
        }

        String userId = getSharedPref("userId");
        if (userId == null || userId.isEmpty()) {
            Log.e(TAG, "User ID is missing.");
            return;
        }

        databaseRef.child("Users").child(userId).child("flatNumber")
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (snapshot.exists()) {
                            String flat = snapshot.getValue(String.class);
                            Log.d(TAG, "User flat: " + flat);
                            fetchVisitorLogs(flat);
                        } else {
                            Log.e(TAG, "Flat number not found for user.");
                        }
                    }

                    @Override public void onCancelled(@NonNull DatabaseError error) {
                        Log.e(TAG, "Failed to fetch flat number", error.toException());
                    }
                });
    }

    private void fetchVisitorLogs(String userFlatNumber) {
        visitorRequests.clear();
        visitorLogsRef = databaseRef.child("societies").child(societyCode).child("visitorLogs");
        visitorLogsListener = new ValueEventListener() {
            @Override public void onDataChange(@NonNull DataSnapshot snapshot) {
                visitorRequests.clear();

                for (DataSnapshot ds : snapshot.getChildren()) {
                    VisitorRequest req = ds.getValue(VisitorRequest.class);
                    if (req != null &&
                            userFlatNumber.equals(req.getFlat()) &&
                            "Pending".equalsIgnoreCase(req.getStatus())) {
                        req.setRequestId(ds.getKey());
                        visitorRequests.add(req);
                    }
                }

                visitorAdapter.notifyDataSetChanged();
                updateUI();
            }

            @Override public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "Failed to fetch visitor logs", error.toException());
            }
        };
        visitorLogsRef.addValueEventListener(visitorLogsListener);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        // ✅ BUG-19 fix: remove persistent listener to prevent memory leak
        if (visitorLogsRef != null && visitorLogsListener != null) {
            visitorLogsRef.removeEventListener(visitorLogsListener);
        }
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

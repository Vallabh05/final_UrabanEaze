package com.example.urbaneaze.models.Watchman;

import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.urbaneaze.models.Common.FacilityBookingAdapter;
import com.example.urbaneaze.R;
import com.example.urbaneaze.models.Common.FacilityBooking;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class WatchmanFacilityBookingActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private FacilityBookingAdapter adapter;
    private List<FacilityBooking> bookingList;
    private DatabaseReference usersRef, societyRef;
    private FirebaseAuth mAuth;
    private static final String TAG = "FacilityBookingsActivity";
    private String societyCode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_watchman_facility_bookings);

        recyclerView = findViewById(R.id.recyclerViewBookings);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        bookingList = new ArrayList<>();
        adapter = new FacilityBookingAdapter(this, bookingList);
        recyclerView.setAdapter(adapter);

        mAuth = FirebaseAuth.getInstance();
        usersRef = FirebaseDatabase.getInstance().getReference("Users");
        societyRef = FirebaseDatabase.getInstance().getReference("societies");

        // Get the watchman's society code
        getWatchmanSociety();
    }

    private void getWatchmanSociety() {
        String userId = mAuth.getCurrentUser() != null ? mAuth.getCurrentUser().getUid() : null;

        if (userId == null) {
            Toast.makeText(this, "User not authenticated", Toast.LENGTH_SHORT).show();
            return;
        }

        usersRef.child(userId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    Log.d(TAG, "User Data: " + snapshot.getValue()); // Debugging log

                    if (snapshot.hasChild("societyCode")) {
                        societyCode = snapshot.child("societyCode").getValue(String.class);
                        Log.d(TAG, "Watchman society code: " + societyCode);

                        if (societyCode != null) {
                            fetchBookings(societyCode);
                        } else {
                            Toast.makeText(WatchmanFacilityBookingActivity.this, "Society code is null", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(WatchmanFacilityBookingActivity.this, "User has no societyCode field", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(WatchmanFacilityBookingActivity.this, "User details not found in Firebase", Toast.LENGTH_SHORT).show();
                    Log.e(TAG, "User snapshot does not exist.");
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "Error fetching watchman society: " + error.getMessage());
            }
        });
    }


    private void fetchBookings(String societyCode) {
        societyRef.child(societyCode).child("bookings").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                bookingList.clear();
                for (DataSnapshot bookingSnapshot : snapshot.getChildren()) {
                    FacilityBooking booking = bookingSnapshot.getValue(FacilityBooking.class);
                    if (booking != null) {
                        bookingList.add(booking);
                    }
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(WatchmanFacilityBookingActivity.this, "Failed to load bookings!", Toast.LENGTH_SHORT).show();
                Log.e(TAG, "Database error: " + error.getMessage());
            }
        });
    }
}

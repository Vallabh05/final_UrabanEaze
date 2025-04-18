package com.example.urbaneaze.models.Watchman;

import android.os.Bundle;
import android.util.Log;
import android.widget.Switch;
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

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class WatchmanFacilityBookingActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private FacilityBookingAdapter adapter;
    private List<FacilityBooking> bookingList;
    private DatabaseReference usersRef, societyRef;
    private FirebaseAuth mAuth;
    private static final String TAG = "FacilityBookingsActivity";
    private String societyCode;
    private Switch switchTodayOnly;
    private boolean showTodayOnly = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_watchman_facility_bookings);

        recyclerView = findViewById(R.id.recyclerViewBookings);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        switchTodayOnly = findViewById(R.id.switchTodayOnly);
        switchTodayOnly.setOnCheckedChangeListener((buttonView, isChecked) -> {
            showTodayOnly = isChecked;
            if (societyCode != null) {
                fetchBookings(societyCode);
            }
        });

        bookingList = new ArrayList<>();
        adapter = new FacilityBookingAdapter(this, bookingList, null); // No cancel listener
        recyclerView.setAdapter(adapter);

        mAuth = FirebaseAuth.getInstance();
        usersRef = FirebaseDatabase.getInstance().getReference("Users");
        societyRef = FirebaseDatabase.getInstance().getReference("societies");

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
                if (snapshot.exists() && snapshot.hasChild("societyCode")) {
                    societyCode = snapshot.child("societyCode").getValue(String.class);
                    if (societyCode != null) {
                        fetchBookings(societyCode);
                    } else {
                        Toast.makeText(WatchmanFacilityBookingActivity.this, "Society code is null", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(WatchmanFacilityBookingActivity.this, "User details not found or missing society code", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "Error fetching watchman society: " + error.getMessage());
            }
        });
    }

    private void fetchBookings(String societyCode) {
        DatabaseReference bookingsRef = societyRef.child(societyCode).child("facility_bookings");

        bookingsRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                bookingList.clear();

                // 🔁 Get today's date string in "yyyy-MM-dd" format
                String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                        .format(Calendar.getInstance().getTime());

                for (DataSnapshot amenitySnapshot : snapshot.getChildren()) {
                    for (DataSnapshot dateSnapshot : amenitySnapshot.getChildren()) {
                        String bookingDate = dateSnapshot.getKey(); // e.g. "2025-04-18"
                        boolean isToday = bookingDate != null && bookingDate.equals(today);

                        if (!showTodayOnly || isToday) {
                            for (DataSnapshot bookingSnapshot : dateSnapshot.getChildren()) {
                                FacilityBooking booking = bookingSnapshot.getValue(FacilityBooking.class);
                                if (booking != null) {
                                    bookingList.add(booking);
                                }
                            }
                        }
                    }
                }

                adapter.notifyDataSetChanged();

                if (bookingList.isEmpty()) {
                    Toast.makeText(WatchmanFacilityBookingActivity.this, "No bookings found.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(WatchmanFacilityBookingActivity.this, "Failed to load bookings!", Toast.LENGTH_SHORT).show();
                Log.e(TAG, "Database error: " + error.getMessage());
            }
        });
    }
}

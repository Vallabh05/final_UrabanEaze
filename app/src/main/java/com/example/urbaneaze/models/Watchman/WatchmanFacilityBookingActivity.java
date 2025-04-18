package com.example.urbaneaze.models.Watchman;

import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.urbaneaze.R;
import com.example.urbaneaze.models.Common.FacilityBooking;
import com.example.urbaneaze.models.Common.FacilityBookingAdapter;
import com.google.android.material.datepicker.CalendarConstraints;
import com.google.android.material.datepicker.DateValidatorPointForward;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;

import java.text.SimpleDateFormat;
import java.util.*;

public class WatchmanFacilityBookingActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private FacilityBookingAdapter adapter;
    private List<FacilityBooking> bookingList;
    private DatabaseReference usersRef, societyRef;
    private FirebaseAuth mAuth;
    private String societyCode;

    private Button btnSelectDate;
    private String selectedDate;

    private static final String TAG = "FacilityBookingsActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_watchman_facility_bookings);

        recyclerView = findViewById(R.id.recyclerViewBookings);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        btnSelectDate = findViewById(R.id.btnSelectDate);
        bookingList = new ArrayList<>();
        adapter = new FacilityBookingAdapter(this, bookingList, null); // no cancel listener
        recyclerView.setAdapter(adapter);

        mAuth = FirebaseAuth.getInstance();
        usersRef = FirebaseDatabase.getInstance().getReference("Users");
        societyRef = FirebaseDatabase.getInstance().getReference("societies");

        // Default to today
        Calendar calendar = Calendar.getInstance();
        selectedDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(calendar.getTime());
        btnSelectDate.setText("Selected: " + selectedDate);

        btnSelectDate.setOnClickListener(v -> openDatePicker());

        getWatchmanSociety();
    }

    private void openDatePicker() {
        CalendarConstraints.Builder constraintsBuilder = new CalendarConstraints.Builder()
                .setValidator(DateValidatorPointForward.now());

        MaterialDatePicker<Long> datePicker = MaterialDatePicker.Builder.datePicker()
                .setTitleText("Select Booking Date")
                .setSelection(MaterialDatePicker.todayInUtcMilliseconds())
                .setCalendarConstraints(constraintsBuilder.build())
                .build();

        datePicker.show(getSupportFragmentManager(), "DATE_PICKER");

        datePicker.addOnPositiveButtonClickListener(selection -> {
            Calendar cal = Calendar.getInstance();
            cal.setTimeInMillis(selection);
            selectedDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(cal.getTime());
            btnSelectDate.setText("Selected: " + selectedDate);

            if (societyCode != null) {
                fetchBookings(societyCode);
            }
        });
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

                for (DataSnapshot amenitySnapshot : snapshot.getChildren()) {
                    DataSnapshot dateSnapshot = amenitySnapshot.child(selectedDate);
                    if (dateSnapshot.exists()) {
                        for (DataSnapshot bookingSnapshot : dateSnapshot.getChildren()) {
                            FacilityBooking booking = bookingSnapshot.getValue(FacilityBooking.class);
                            if (booking != null) {
                                bookingList.add(booking);
                            }
                        }
                    }
                }

                adapter.notifyDataSetChanged();

                if (bookingList.isEmpty()) {
                    Toast.makeText(WatchmanFacilityBookingActivity.this, "No bookings found for selected date.", Toast.LENGTH_SHORT).show();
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

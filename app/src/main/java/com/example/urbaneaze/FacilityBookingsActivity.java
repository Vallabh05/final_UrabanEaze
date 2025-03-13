package com.example.urbaneaze;

import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.urbaneaze.models.FacilityBooking;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class FacilityBookingsActivity extends AppCompatActivity {
    private RecyclerView bookingsRecyclerView;
    private FacilityBookingAdapter adapter;
    private DatabaseReference databaseRef;
    private List<FacilityBooking> bookingList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_facility_bookings);

        bookingsRecyclerView = findViewById(R.id.bookingsRecyclerView);
        bookingsRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new FacilityBookingAdapter(bookingList);
        bookingsRecyclerView.setAdapter(adapter);

        databaseRef = FirebaseDatabase.getInstance().getReference("facilityBookings");
        fetchFacilityBookings();
    }

    private void fetchFacilityBookings() {
        databaseRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                bookingList.clear();
                if (snapshot.exists()) {
                    for (DataSnapshot bookingSnapshot : snapshot.getChildren()) {
                        FacilityBooking booking = bookingSnapshot.getValue(FacilityBooking.class);
                        if (booking != null) {
                            bookingList.add(booking);
                        }
                    }
                    adapter.notifyDataSetChanged();
                } else {
                    Toast.makeText(FacilityBookingsActivity.this, "No bookings found", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(FacilityBookingsActivity.this, "Error fetching bookings: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}

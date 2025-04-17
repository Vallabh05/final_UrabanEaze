package com.example.urbaneaze.models.Common;


import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.urbaneaze.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;

import java.util.ArrayList;
import java.util.List;

public class OwnerBookingsActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private OwnerBookingAdapter adapter;
    private final List<FacilityBooking> bookingList = new ArrayList<>();
    private FirebaseDatabase database;
    private FirebaseAuth auth;
    String[] amenities = AmenityUtils.AMENITIES;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_owner_bookings);

        recyclerView = findViewById(R.id.recyclerOwnerBookings);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new OwnerBookingAdapter(bookingList, this::cancelBooking);
        recyclerView.setAdapter(adapter);

        database = FirebaseDatabase.getInstance();
        auth = FirebaseAuth.getInstance();

        loadUserBookings();
    }

    private void loadUserBookings() {
        bookingList.clear();

        for (String amenity : amenities){
            DatabaseReference amenityRef = database.getReference("facility_bookings").child(amenity);

            amenityRef.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    for (DataSnapshot dateSnapshot : snapshot.getChildren()) {
                        for (DataSnapshot bookingSnapshot : dateSnapshot.getChildren()) {
                            FacilityBooking booking = bookingSnapshot.getValue(FacilityBooking.class);
                            if (booking != null && booking.getUserId().equals(auth.getUid())) {
                                booking.setId(bookingSnapshot.getKey());
                                bookingList.add(booking);
                            }
                        }
                    }
                    adapter.notifyDataSetChanged();
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    Toast.makeText(OwnerBookingsActivity.this, "Failed to load bookings", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    private void cancelBooking(FacilityBooking booking) {
        database.getReference("facility_bookings")
                .child(booking.getAmenity())
                .child(booking.getDate())
                .child(booking.getId())
                .removeValue()
                .addOnSuccessListener(unused -> {
                    bookingList.remove(booking);
                    adapter.notifyDataSetChanged();
                    Toast.makeText(this, "Booking cancelled.", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Cancellation failed.", Toast.LENGTH_SHORT).show());
    }
}

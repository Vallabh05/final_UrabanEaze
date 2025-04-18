package com.example.urbaneaze.models.Common;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.urbaneaze.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;

import java.util.ArrayList;
import java.util.List;

public class UserBookingsActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private TextView txtNoBookings;
    private FacilityBookingAdapter bookingAdapter;
    private List<FacilityBooking> userBookings = new ArrayList<>();
    private String userId;
    private String societyCode = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_bookings);

        recyclerView = findViewById(R.id.recyclerUserBookings);
        txtNoBookings = findViewById(R.id.txtNoBookings);
        userId = FirebaseAuth.getInstance().getUid();

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        bookingAdapter = new FacilityBookingAdapter(this, userBookings, this::cancelBooking);
        recyclerView.setAdapter(bookingAdapter);

        fetchSocietyCodeAndBookings();
    }

    private void fetchSocietyCodeAndBookings() {
        FirebaseDatabase.getInstance().getReference("Users").child(userId)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        societyCode = snapshot.child("societyCode").getValue(String.class);
                        fetchUserBookings();
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Toast.makeText(UserBookingsActivity.this, "Error fetching user data", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void fetchUserBookings() {
        DatabaseReference bookingsRef = FirebaseDatabase.getInstance().getReference("societies")
                .child(societyCode)
                .child("facility_bookings");

        userBookings.clear();

        bookingsRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                for (DataSnapshot amenitySnap : snapshot.getChildren()) { // e.g. Gym
                    String amenityName = amenitySnap.getKey();

                    for (DataSnapshot dateSnap : amenitySnap.getChildren()) { // e.g. 2025-04-18
                        String bookingDate = dateSnap.getKey();

                        for (DataSnapshot bookingSnap : dateSnap.getChildren()) {
                            FacilityBooking booking = bookingSnap.getValue(FacilityBooking.class);
                            if (booking != null && booking.getUserId().equals(userId)) {
                                booking.setId(bookingSnap.getKey());
                                booking.setAmenity(amenityName); // Ensure amenity is set
                                booking.setDate(bookingDate); // Ensure date is set
                                userBookings.add(booking);
                            }
                        }
                    }
                }

                bookingAdapter.setData(userBookings);
                txtNoBookings.setVisibility(userBookings.isEmpty() ? View.VISIBLE : View.GONE);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(UserBookingsActivity.this, "Failed to load bookings", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void cancelBooking(FacilityBooking booking) {
        new AlertDialog.Builder(this)
                .setTitle("Cancel Booking")
                .setMessage("Are you sure you want to cancel this booking?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    FirebaseDatabase.getInstance().getReference("societies")
                            .child(societyCode)
                            .child("facility_bookings")
                            .child(booking.getAmenity())
                            .child(booking.getDate())
                            .child(booking.getId())
                            .removeValue()
                            .addOnSuccessListener(aVoid -> {
                                Toast.makeText(this, "Booking cancelled", Toast.LENGTH_SHORT).show();
                                userBookings.remove(booking);
                                bookingAdapter.setData(userBookings);
                                txtNoBookings.setVisibility(userBookings.isEmpty() ? View.VISIBLE : View.GONE);
                            })
                            .addOnFailureListener(e ->
                                    Toast.makeText(this, "Failed to cancel booking", Toast.LENGTH_SHORT).show());
                })
                .setNegativeButton("No", null)
                .show();
    }

}

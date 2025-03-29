package com.example.urbaneaze.models.Common;

import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.urbaneaze.R;
import com.google.firebase.database.*;

import java.text.SimpleDateFormat;
import java.util.*;

public class ViewFacilityBookingsActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private FacilityBookingAdapter adapter;
    private List<FacilityBooking> bookingList = new ArrayList<>();
    private DatabaseReference bookingRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(com.example.urbaneaze.R.layout.activity_view_facility_bookings);

        // ✅ Optional toolbar back button
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Facility Bookings");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        recyclerView = findViewById(R.id.facilityBookingsRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new FacilityBookingAdapter(this, bookingList);
        recyclerView.setAdapter(adapter);

        bookingRef = FirebaseDatabase.getInstance().getReference("facility_bookings");

        fetchBookingsForTodayAndTomorrow();
    }

    // ✅ Handle back arrow from toolbar
    @Override
    public boolean onSupportNavigateUp() {
        finish(); // Go back to dashboard
        return true;
    }

    private void fetchBookingsForTodayAndTomorrow() {
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_YEAR, 1);
        String tomorrow = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(cal.getTime());

        bookingRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                bookingList.clear();

                for (DataSnapshot ds : snapshot.getChildren()) {
                    FacilityBooking booking = ds.getValue(FacilityBooking.class);
                    if (booking != null) {
                        String date = booking.getSelectedDate();
                        if (date != null && (date.equals(today) || date.equals(tomorrow))) {
                            bookingList.add(booking);
                        }
                    }
                }

                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(ViewFacilityBookingsActivity.this, "Failed to load bookings.", Toast.LENGTH_SHORT).show();
            }
        });
    }
}

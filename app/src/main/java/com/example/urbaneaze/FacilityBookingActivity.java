package com.example.urbaneaze;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FacilityBookingActivity extends AppCompatActivity {

    private RecyclerView amenitiesRecyclerView;
    private DatabaseReference databaseRef;
    private FirebaseAuth mAuth;
    private List<String> selectedAmenities;
    private AmenitiesAdapter amenitiesAdapter;
    private Button btnBook;
    private TextView txtSelectedDate, txtSelectedTime;
    private Calendar selectedDate;
    private int selectedDuration;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_facility_booking);

        amenitiesRecyclerView = findViewById(R.id.amenitiesRecyclerView);
        amenitiesRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        btnBook = findViewById(R.id.btnBook);
        txtSelectedDate = findViewById(R.id.txtSelectedDate);
        txtSelectedTime = findViewById(R.id.txtSelectedTime);

        mAuth = FirebaseAuth.getInstance();
        databaseRef = FirebaseDatabase.getInstance().getReference();
        selectedAmenities = new ArrayList<>();
        amenitiesAdapter = new AmenitiesAdapter(selectedAmenities, this);

        amenitiesRecyclerView.setAdapter(amenitiesAdapter);

        fetchUserSocietyId();

        txtSelectedDate.setOnClickListener(v -> showDatePicker());
        txtSelectedTime.setOnClickListener(v -> showTimePicker());
        btnBook.setOnClickListener(v -> bookAmenities());
    }

    private void fetchUserSocietyId() {
        String userId = mAuth.getCurrentUser().getUid();
        databaseRef.child("Users").child(userId).child("societyId").get()
                .addOnSuccessListener(snapshot -> {
                    if (snapshot.exists()) {
                        String societyId = snapshot.getValue(String.class);
                        fetchAmenities(societyId);
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to fetch society ID", Toast.LENGTH_SHORT).show();
                });
    }

    private void fetchAmenities(String societyId) {
        databaseRef.child("societies").child(societyId).child("amenities").get()
                .addOnSuccessListener(snapshot -> {
                    selectedAmenities.clear();
                    for (DataSnapshot amenitySnapshot : snapshot.getChildren()) {
                        String amenity = amenitySnapshot.getValue(String.class);
                        selectedAmenities.add(amenity);
                    }
                    checkAvailableAmenities(societyId);
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to fetch amenities", Toast.LENGTH_SHORT).show();
                });
    }

    private void checkAvailableAmenities(String societyId) {
        databaseRef.child("bookings").child(societyId).get()
                .addOnSuccessListener(snapshot -> {
                    List<String> unavailableAmenities = new ArrayList<>();
                    for (DataSnapshot bookingSnapshot : snapshot.getChildren()) {
                        Map<String, Object> bookingData = (Map<String, Object>) bookingSnapshot.getValue();
                        long bookedDate = (long) bookingData.get("date");
                        if (bookedDate == selectedDate.getTimeInMillis()) {
                            List<String> bookedAmenities = (List<String>) bookingData.get("amenities");
                            unavailableAmenities.addAll(bookedAmenities);
                        }
                    }
                    selectedAmenities.removeAll(unavailableAmenities);
                    amenitiesAdapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to check availability", Toast.LENGTH_SHORT).show();
                });
    }

    private void showDatePicker() {
        Calendar today = Calendar.getInstance();
        DatePickerDialog datePicker = new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            selectedDate = Calendar.getInstance();
            selectedDate.set(year, month, dayOfMonth);
            txtSelectedDate.setText(dayOfMonth + "/" + (month + 1) + "/" + year);
            checkAvailableAmenities(mAuth.getCurrentUser().getUid());
        }, today.get(Calendar.YEAR), today.get(Calendar.MONTH), today.get(Calendar.DAY_OF_MONTH));

        datePicker.getDatePicker().setMinDate(today.getTimeInMillis());
        today.add(Calendar.DAY_OF_MONTH, 1);
        datePicker.getDatePicker().setMaxDate(today.getTimeInMillis());
        datePicker.show();
    }

    private void showTimePicker() {
        final String[] durations = {"1 Hour", "2 Hours"};
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Select Booking Duration")
                .setItems(durations, (dialog, which) -> {
                    selectedDuration = which + 1;
                    txtSelectedTime.setText(durations[which]);
                }).show();
    }

    private void bookAmenities() {
        if (selectedAmenities.isEmpty() || selectedDate == null || selectedDuration == 0) {
            Toast.makeText(this, "Please select amenities, date, and duration", Toast.LENGTH_SHORT).show();
            return;
        }

        if (selectedAmenities.size() > 3) {
            Toast.makeText(this, "You can only book up to 3 amenities", Toast.LENGTH_SHORT).show();
            return;
        }

        String userId = mAuth.getCurrentUser().getUid();
        String bookingId = databaseRef.child("bookings").child(userId).push().getKey();

        Map<String, Object> bookingDetails = new HashMap<>();
        bookingDetails.put("amenities", selectedAmenities);
        bookingDetails.put("date", selectedDate.getTimeInMillis());
        bookingDetails.put("duration", selectedDuration);

        databaseRef.child("bookings").child(userId).child(bookingId).setValue(bookingDetails)
                .addOnSuccessListener(aVoid -> Toast.makeText(this, "Booking successful!", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> Toast.makeText(this, "Booking failed!", Toast.LENGTH_SHORT).show());
    }
}

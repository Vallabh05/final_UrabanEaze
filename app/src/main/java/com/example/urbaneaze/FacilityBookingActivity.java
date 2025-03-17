package com.example.urbaneaze;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class FacilityBookingActivity extends AppCompatActivity {

    private DatabaseReference usersRef, societyRef, bookingRef;
    private Spinner spinnerAmenities, spinnerTimeSlot;
    private TextView txtFacilitySelectedDate;
    private Button btnFacilityBook;
    private String userSocietyCode = "";

    private List<String> availableAmenities = new ArrayList<>();
    private FirebaseAuth mAuth;
    private FirebaseUser currentUser;

    // ✅ Set of allowed amenities for filtering
    private final Set<String> allowedAmenities = new HashSet<>(List.of(
            "Gym", "Swimming Pool", "Clubhouse", "Community Hall", "Yoga Room",
            "Spa", "Indoor Games Room", "Tennis Court", "Basketball Court", "Badminton Court",
            "Jogging Track", "Cycling Track", "BBQ Area", "Movie Theater", "Banquet Hall",
            "Private Cinema", "Sky Lounge", "Infinity Pool", "Jacuzzi", "Sauna",
            "Steam Room", "Meditation Room", "Terrace Garden", "Event Plaza", "Workshop Room",
            "Cricket Pitch", "Mini Golf Course", "Climbing Wall", "Virtual Gaming Zone", "VR Room",
            "Gaming Arcade", "Community Kitchen", "Private Dining Area", "Music Room", "Dance Studio",
            "Art Studio", "Reading Room", "Observation Deck"
    ));

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_facility_booking);

        // Initialize Views
        spinnerAmenities = findViewById(R.id.spinnerAmenities);
        spinnerTimeSlot = findViewById(R.id.spinnerTimeSlot);
        txtFacilitySelectedDate = findViewById(R.id.txtFacilitySelectedDate);
        btnFacilityBook = findViewById(R.id.btnFacilityBook);

        // Firebase Initialization
        mAuth = FirebaseAuth.getInstance();
        currentUser = mAuth.getCurrentUser();
        usersRef = FirebaseDatabase.getInstance().getReference("Users");
        societyRef = FirebaseDatabase.getInstance().getReference("societies");
        bookingRef = FirebaseDatabase.getInstance().getReference("facility_bookings");

        if (currentUser == null) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Time Slot Spinner
        ArrayAdapter<String> timeAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item,
                new String[]{"1 Hour", "2 Hours"});
        spinnerTimeSlot.setAdapter(timeAdapter);

        // Fetch user's society code and amenities
        fetchUserSocietyCode();

        // Date Picker Setup
        txtFacilitySelectedDate.setOnClickListener(v -> showDatePicker());

        // Book Facility
        btnFacilityBook.setOnClickListener(view -> bookFacility());
    }

    private void fetchUserSocietyCode() {
        usersRef.child(currentUser.getUid()).child("societyCode").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    userSocietyCode = snapshot.getValue(String.class);
                    loadSocietyAmenities(userSocietyCode);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(FacilityBookingActivity.this, "Failed to fetch society", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadSocietyAmenities(String societyCode) {
        societyRef.child(societyCode).child("amenities").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                availableAmenities.clear();
                for (DataSnapshot amenitySnapshot : snapshot.getChildren()) {
                    String amenity = amenitySnapshot.getValue(String.class);
                    if (amenity != null && allowedAmenities.contains(amenity)) {
                        availableAmenities.add(amenity);
                    }
                }

                if (availableAmenities.isEmpty()) {
                    availableAmenities.add("No Amenities Available");
                }

                ArrayAdapter<String> amenitiesAdapter = new ArrayAdapter<>(FacilityBookingActivity.this,
                        android.R.layout.simple_spinner_dropdown_item, availableAmenities);
                spinnerAmenities.setAdapter(amenitiesAdapter);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(FacilityBookingActivity.this, "Failed to load amenities", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showDatePicker() {
        Calendar today = Calendar.getInstance();
        DatePickerDialog datePickerDialog = new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            Calendar selectedDate = Calendar.getInstance();
            selectedDate.set(year, month, dayOfMonth);
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            txtFacilitySelectedDate.setText(sdf.format(selectedDate.getTime()));
        }, today.get(Calendar.YEAR), today.get(Calendar.MONTH), today.get(Calendar.DAY_OF_MONTH));

        Calendar maxDate = Calendar.getInstance();
        maxDate.add(Calendar.DAY_OF_MONTH, 1);

        datePickerDialog.getDatePicker().setMinDate(today.getTimeInMillis());
        datePickerDialog.getDatePicker().setMaxDate(maxDate.getTimeInMillis());
        datePickerDialog.show();
    }

    private void bookFacility() {
        String selectedDate = txtFacilitySelectedDate.getText().toString();
        String selectedTimeSlot = spinnerTimeSlot.getSelectedItem().toString();
        String selectedAmenity = spinnerAmenities.getSelectedItem().toString();

        if (selectedAmenity.equals("No Amenities Available")) {
            Toast.makeText(this, "No amenities available for booking", Toast.LENGTH_SHORT).show();
            return;
        }

        if (selectedDate.isEmpty()) {
            Toast.makeText(this, "Please select a date", Toast.LENGTH_SHORT).show();
            return;
        }

        String bookingId = bookingRef.push().getKey();
        Map<String, Object> bookingData = new HashMap<>();
        bookingData.put("userId", currentUser.getUid());
        bookingData.put("userName", currentUser.getEmail());
        bookingData.put("date", selectedDate);
        bookingData.put("timeSlot", selectedTimeSlot);
        bookingData.put("amenity", selectedAmenity);
        bookingData.put("societyCode", userSocietyCode);

        bookingRef.child(bookingId).setValue(bookingData)
                .addOnSuccessListener(unused -> Toast.makeText(FacilityBookingActivity.this, "Booking Successful!", Toast.LENGTH_LONG).show())
                .addOnFailureListener(e -> Toast.makeText(FacilityBookingActivity.this, "Booking Failed!", Toast.LENGTH_SHORT).show());
    }
}

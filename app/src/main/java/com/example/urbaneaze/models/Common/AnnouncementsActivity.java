package com.example.urbaneaze.models.Common;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.NumberPicker;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.example.urbaneaze.R;
import com.example.urbaneaze.models.Admin.AdminDashboardActivity;
import com.example.urbaneaze.models.Members.MemberDashboardActivity;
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

public class AnnouncementsActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_announcements);

        TextView textView = findViewById(R.id.textViewAnnouncements);
        textView.setText("No new announcements at the moment.");
    }

    public static class FacilityBookingActivity extends AppCompatActivity {

        private DatabaseReference usersRef, societyRef, bookingRef;
        private TextView txtFacilitySelectedDate;
        private Spinner spinnerAmenities, spinnerStartAMPM, spinnerEndAMPM;
        private NumberPicker numberPickerStartHour, numberPickerEndHour;
        private Button btnFacilityBook;
        private String userSocietyCode = "";
        private FirebaseAuth mAuth;
        private FirebaseUser currentUser;

        private final List<String> availableAmenities = new ArrayList<>();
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

            txtFacilitySelectedDate = findViewById(R.id.txtFacilitySelectedDate);
            spinnerAmenities = findViewById(R.id.spinnerAmenities);
            spinnerStartAMPM = findViewById(R.id.spinnerStartAMPM);
            spinnerEndAMPM = findViewById(R.id.spinnerEndAMPM);
            numberPickerStartHour = findViewById(R.id.numberPickerStartHour);
            numberPickerEndHour = findViewById(R.id.numberPickerEndHour);
            btnFacilityBook = findViewById(R.id.btnFacilityBook);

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

            setupTimePickers();
            setupAMPMSpinners();
            fetchUserSocietyCode();

            txtFacilitySelectedDate.setOnClickListener(v -> showDatePicker());
            btnFacilityBook.setOnClickListener(v -> bookFacility());
        }

        private void setupTimePickers() {
            numberPickerStartHour.setMinValue(1);
            numberPickerStartHour.setMaxValue(12);
            numberPickerEndHour.setMinValue(1);
            numberPickerEndHour.setMaxValue(12);
        }

        private void setupAMPMSpinners() {
            ArrayAdapter<String> ampmAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, new String[]{"AM", "PM"});
            ampmAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spinnerStartAMPM.setAdapter(ampmAdapter);
            spinnerEndAMPM.setAdapter(ampmAdapter);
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
                    ArrayAdapter<String> adapter = new ArrayAdapter<>(FacilityBookingActivity.this,
                            android.R.layout.simple_spinner_item, availableAmenities);
                    adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    spinnerAmenities.setAdapter(adapter);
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
                txtFacilitySelectedDate.setText(new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(selectedDate.getTime()));
            }, today.get(Calendar.YEAR), today.get(Calendar.MONTH), today.get(Calendar.DAY_OF_MONTH));
            datePickerDialog.show();
        }

        private void bookFacility() {
            String selectedDate = txtFacilitySelectedDate.getText().toString();
            if (selectedDate.isEmpty()) {
                Toast.makeText(this, "Please select a date", Toast.LENGTH_SHORT).show();
                return;
            }

            if (spinnerAmenities.getSelectedItem() == null) {
                Toast.makeText(this, "Please select an amenity", Toast.LENGTH_SHORT).show();
                return;
            }

            String selectedAmenity = spinnerAmenities.getSelectedItem().toString();
            int startHour = convertTo24Hour(numberPickerStartHour.getValue(), spinnerStartAMPM.getSelectedItem().toString());
            int endHour = convertTo24Hour(numberPickerEndHour.getValue(), spinnerEndAMPM.getSelectedItem().toString());

            int duration = endHour - startHour;
            if (endHour <= startHour || duration < 1 || duration > 2) {
                Toast.makeText(this, "Booking must be for 1 or 2 hours max.", Toast.LENGTH_SHORT).show();
                return;
            }

            String bookingId = bookingRef.push().getKey();
            Map<String, Object> bookingData = new HashMap<>();
            bookingData.put("userId", currentUser.getUid());
            bookingData.put("userName", currentUser.getEmail());
            bookingData.put("date", selectedDate);
            bookingData.put("startTime", startHour);
            bookingData.put("endTime", endHour);
            bookingData.put("amenity", selectedAmenity);
            bookingData.put("societyCode", userSocietyCode);

            bookingRef.child(bookingId).setValue(bookingData)
                    .addOnSuccessListener(unused -> {
                        // Get role and redirect
                        usersRef.child(currentUser.getUid()).child("role").addListenerForSingleValueEvent(new ValueEventListener() {
                            @Override
                            public void onDataChange(@NonNull DataSnapshot snapshot) {
                                String role = snapshot.exists() ? snapshot.getValue(String.class) : "";

                                Toast.makeText(FacilityBookingActivity.this, "Booking Successful!", Toast.LENGTH_SHORT).show();

                                if (role.equalsIgnoreCase("admin")) {
                                    startActivity(new Intent(FacilityBookingActivity.this, AdminDashboardActivity.class));
                                } else {
                                    startActivity(new Intent(FacilityBookingActivity.this, MemberDashboardActivity.class));
                                }
                                finish();
                            }

                            @Override
                            public void onCancelled(@NonNull DatabaseError error) {
                                Toast.makeText(FacilityBookingActivity.this, "Redirect failed, but booking done", Toast.LENGTH_SHORT).show();
                            }
                        });
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, "Failed to book facility: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        }



        private int convertTo24Hour(int hour, String ampm) {
            if (ampm.equals("PM") && hour != 12) return hour + 12;
            if (ampm.equals("AM") && hour == 12) return 0;
            return hour;
        }
    }
}

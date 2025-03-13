package com.example.urbaneaze;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.LinearLayout;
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
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class FacilityBookingActivity extends AppCompatActivity {

    private DatabaseReference usersRef, societyRef, bookingRef;
    private List<String> availableAmenities = new ArrayList<>();
    private LinearLayout layoutAmenitiesContainer;
    private Spinner spinnerTimeSlot;
    private TextView txtFacilitySelectedDate;
    private Button btnFacilityBook;
    private String userSocietyCode = "";

    private FirebaseAuth mAuth;
    private FirebaseUser currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_facility_booking);

        layoutAmenitiesContainer = findViewById(R.id.layoutAmenitiesContainer);
        txtFacilitySelectedDate = findViewById(R.id.txtFacilitySelectedDate);
        spinnerTimeSlot = findViewById(R.id.spinnerTimeSlot);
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
        // 📌 Add 1 Hour & 2 Hours Time Slots to Spinner
        ArrayAdapter<String> timeAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item,
                new String[]{"1 Hour", "2 Hours"});

        spinnerTimeSlot.setAdapter(timeAdapter);

        // Get user's society code
        fetchUserSocietyCode();

        // Date Picker for selecting only today or tomorrow
        txtFacilitySelectedDate.setOnClickListener(v -> showDatePicker());

        // Handle facility booking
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
                for (DataSnapshot amenitySnapshot : snapshot.getChildren()) {
                    String amenity = amenitySnapshot.getValue(String.class);
                    availableAmenities.add(amenity);
                    addCheckBoxDynamically(amenity);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(FacilityBookingActivity.this, "Failed to load amenities", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void addCheckBoxDynamically(String amenityName) {
        CheckBox checkBox = new CheckBox(this);
        checkBox.setText(amenityName);
        checkBox.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));

        // ✅ Add Listener to Restrict Max 3 Selections
        checkBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            int checkedCount = getCheckedAmenitiesCount();
            if (isChecked && checkedCount > 3) {
                checkBox.setChecked(false);
                Toast.makeText(FacilityBookingActivity.this, "You can select up to 3 amenities only!", Toast.LENGTH_SHORT).show();
            }
        });

        layoutAmenitiesContainer.addView(checkBox);
    }

    // 📌 Function to Count Selected Amenities
    private int getCheckedAmenitiesCount() {
        int count = 0;
        for (int i = 0; i < layoutAmenitiesContainer.getChildCount(); i++) {
            View view = layoutAmenitiesContainer.getChildAt(i);
            if (view instanceof CheckBox) {
                CheckBox checkBox = (CheckBox) view;
                if (checkBox.isChecked()) {
                    count++;
                }
            }
        }
        return count;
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
        List<String> selectedAmenities = new ArrayList<>();

        for (int i = 0; i < layoutAmenitiesContainer.getChildCount(); i++) {
            View view = layoutAmenitiesContainer.getChildAt(i);
            if (view instanceof CheckBox) {
                CheckBox checkBox = (CheckBox) view;
                if (checkBox.isChecked()) {
                    selectedAmenities.add(checkBox.getText().toString());
                }
            }
        }

        if (selectedAmenities.isEmpty()) {
            Toast.makeText(this, "Please select at least one amenity", Toast.LENGTH_SHORT).show();
            return;
        }

        if (selectedDate.isEmpty()) {
            Toast.makeText(this, "Please select a date", Toast.LENGTH_SHORT).show();
            return;
        }

        // Store booking in Firebase
        String bookingId = bookingRef.push().getKey();
        Map<String, Object> bookingData = new HashMap<>();
        bookingData.put("userId", currentUser.getUid());
        bookingData.put("userName", currentUser.getEmail());
        bookingData.put("date", selectedDate);
        bookingData.put("timeSlot", selectedTimeSlot);
        bookingData.put("amenities", selectedAmenities);
        bookingData.put("societyCode", userSocietyCode);

        bookingRef.child(bookingId).setValue(bookingData)
                .addOnSuccessListener(unused -> {
                    Toast.makeText(FacilityBookingActivity.this, "Booking Successful!", Toast.LENGTH_LONG).show();
                })
                .addOnFailureListener(e -> Toast.makeText(FacilityBookingActivity.this, "Booking Failed!", Toast.LENGTH_SHORT).show());
    }
}

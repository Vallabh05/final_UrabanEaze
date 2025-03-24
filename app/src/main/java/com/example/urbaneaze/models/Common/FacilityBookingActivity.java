package com.example.urbaneaze.models.Common;

import com.example.urbaneaze.R;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.util.Log;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.*;
import java.util.*;

public class FacilityBookingActivity extends AppCompatActivity {

    private DatabaseReference usersRef, societyRef;
    private TextView txtFacilitySelectedDate;
    private NumberPicker numberPickerStartHour, numberPickerEndHour;
    private Spinner spinnerStartAMPM, spinnerEndAMPM, spinnerAmenities;
    private Button btnFacilityBook;
    private String userSocietyCode = "";
    private String userRole = "";
    private FirebaseAuth mAuth;
    private FirebaseUser currentUser;
    private List<String> availableAmenities = new ArrayList<>();
    private ArrayAdapter<String> amenitiesAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_facility_booking);

        // Initialize UI Components
        txtFacilitySelectedDate = findViewById(R.id.txtFacilitySelectedDate);
        numberPickerStartHour = findViewById(R.id.numberPickerStartHour);
        numberPickerEndHour = findViewById(R.id.numberPickerEndHour);
        spinnerStartAMPM = findViewById(R.id.spinnerStartAMPM);
        spinnerEndAMPM = findViewById(R.id.spinnerEndAMPM);
        spinnerAmenities = findViewById(R.id.spinnerAmenities);
        btnFacilityBook = findViewById(R.id.btnFacilityBook);

        // Initialize Firebase
        mAuth = FirebaseAuth.getInstance();
        currentUser = mAuth.getCurrentUser();
        usersRef = FirebaseDatabase.getInstance().getReference("Users");
        societyRef = FirebaseDatabase.getInstance().getReference("societies");

        if (currentUser == null) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Set up Spinner adapter
        amenitiesAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, availableAmenities);
        spinnerAmenities.setAdapter(amenitiesAdapter);

        fetchUserRole();
        setupTimePickers();
        setupAMPMSpinners();

        txtFacilitySelectedDate.setOnClickListener(v -> showDatePicker());
        btnFacilityBook.setOnClickListener(v -> storeBookingInDB());
    }

    // Fetch user role and society code
    private void fetchUserRole() {
        String userId = currentUser.getUid();

        usersRef.child(userId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    userRole = snapshot.child("role").getValue(String.class);
                    userSocietyCode = snapshot.child("societyCode").getValue(String.class);

                    if (userRole == null || userRole.equalsIgnoreCase("pending") || userSocietyCode == null) {
                        fetchUserRoleFromSociety(userId);
                    } else {
                        loadSocietyAmenities();
                    }
                } else {
                    fetchUserRoleFromSociety(userId);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("FirebaseError", "Failed to fetch user data", error.toException());
            }
        });
    }

    private void fetchUserRoleFromSociety(String userId) {
        societyRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                for (DataSnapshot societySnapshot : snapshot.getChildren()) {
                    String societyCode = societySnapshot.getKey();
                    DataSnapshot membersSnapshot = societySnapshot.child("members");

                    if (membersSnapshot.hasChild(userId)) {
                        userRole = membersSnapshot.child(userId).child("role").exists()
                                ? membersSnapshot.child(userId).child("role").getValue(String.class)
                                : "Member";

                        userSocietyCode = societyCode;

                        loadSocietyAmenities();
                        return;
                    }
                }
                Toast.makeText(FacilityBookingActivity.this, "User not associated with any society", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("FirebaseError", "Failed to fetch user role from societies", error.toException());
            }
        });
    }

    private void loadSocietyAmenities() {
        if (userSocietyCode.isEmpty()) {
            Toast.makeText(FacilityBookingActivity.this, "No society linked", Toast.LENGTH_SHORT).show();
            return;
        }

        societyRef.child(userSocietyCode).child("amenities").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                availableAmenities.clear();

                if (snapshot.exists()) {
                    for (DataSnapshot amenitySnapshot : snapshot.getChildren()) {
                        String amenity = amenitySnapshot.getValue(String.class);
                        if (amenity != null) {
                            availableAmenities.add(amenity);
                        }
                    }
                }

                if (availableAmenities.isEmpty()) {
                    availableAmenities.add("No amenities available");
                }

                runOnUiThread(() -> amenitiesAdapter.notifyDataSetChanged());
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("FirebaseError", "Failed to load amenities", error.toException());
            }
        });
    }

    private void setupTimePickers() {
        numberPickerStartHour.setMinValue(1);
        numberPickerStartHour.setMaxValue(12);
        numberPickerEndHour.setMinValue(1);
        numberPickerEndHour.setMaxValue(12);
    }

    private void setupAMPMSpinners() {
        List<String> ampmOptions = Arrays.asList("AM", "PM");
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, ampmOptions);
        spinnerStartAMPM.setAdapter(adapter);
        spinnerEndAMPM.setAdapter(adapter);
    }

    private void showDatePicker() {
        Calendar today = Calendar.getInstance();
        new DatePickerDialog(this, (view, year, month, dayOfMonth) ->
                txtFacilitySelectedDate.setText(year + "-" + (month + 1) + "-" + dayOfMonth),
                today.get(Calendar.YEAR), today.get(Calendar.MONTH), today.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void storeBookingInDB() {
        String selectedDate = txtFacilitySelectedDate.getText().toString();
        String selectedAmenity = spinnerAmenities.getSelectedItem().toString();
        int startHour = numberPickerStartHour.getValue();
        int endHour = numberPickerEndHour.getValue();
        String startAMPM = spinnerStartAMPM.getSelectedItem().toString();
        String endAMPM = spinnerEndAMPM.getSelectedItem().toString();

        if (selectedAmenity.equals("No amenities available")) {
            Toast.makeText(this, "Please select a valid amenity", Toast.LENGTH_SHORT).show();
            return;
        }

        String startTime = startHour + " " + startAMPM;
        String endTime = endHour + " " + endAMPM;
        String userId = currentUser.getUid();

        // Fetch username from Users node
        usersRef.child(userId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists() && snapshot.child("name").exists()) {
                    String username = snapshot.child("name").getValue(String.class);

                    // Store booking in DB
                    String bookingId = societyRef.child(userSocietyCode).child("bookings").push().getKey();
                    Map<String, Object> bookingData = new HashMap<>();
                    bookingData.put("username", username);  // ✅ Storing Username Instead of User ID
                    bookingData.put("selectedAmenity", selectedAmenity);
                    bookingData.put("selectedDate", selectedDate);
                    bookingData.put("startTime", startTime);
                    bookingData.put("endTime", endTime);

                    societyRef.child(userSocietyCode).child("bookings").child(bookingId).setValue(bookingData)
                            .addOnSuccessListener(aVoid -> Toast.makeText(FacilityBookingActivity.this, "Booking Successful!", Toast.LENGTH_SHORT).show())
                            .addOnFailureListener(e -> Log.e("FirebaseError", "Failed to store booking", e));
                } else {
                    Toast.makeText(FacilityBookingActivity.this, "Failed to fetch username", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("FirebaseError", "Failed to fetch user data", error.toException());
            }
        });
    }

}

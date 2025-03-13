package com.example.urbaneaze;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.urbaneaze.models.FacilityBooking;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class FacilityBookingActivity extends AppCompatActivity {

    private RecyclerView amenitiesRecyclerView;
    private Button btnSelectDate, btnSelectTime, btnBook;
    private TextView txtSelectedDate, txtSelectedTime;
    private DatabaseReference databaseReference;
    private List<String> selectedAmenities = new ArrayList<>();
    private String selectedDate = "", selectedTime = "";
    private AmenitiesAdapter amenityAdapter;
    private List<String> amenityList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_facility_booking);

        // Initialize views
        amenitiesRecyclerView = findViewById(R.id.amenitiesRecyclerView);
        btnSelectDate = findViewById(R.id.btnSelectDate);
        btnSelectTime = findViewById(R.id.btnSelectTime);
        btnBook = findViewById(R.id.btnBook);
        txtSelectedDate = findViewById(R.id.txtSelectedDate);
        txtSelectedTime = findViewById(R.id.txtSelectedTime);

        // Firebase reference
        databaseReference = FirebaseDatabase.getInstance().getReference("Amenities");

        // RecyclerView setup
        amenitiesRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        amenityList = new ArrayList<>();
        amenityAdapter = new AmenitiesAdapter(amenityList, this::handleAmenitySelection);
        amenitiesRecyclerView.setAdapter(amenityAdapter);

        // Fetch amenities
        fetchAmenities();

        // Date Picker (Only Today & Tomorrow)
        btnSelectDate.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();
            DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                    (view, year, month, dayOfMonth) -> {
                        Calendar selectedCalendar = Calendar.getInstance();
                        selectedCalendar.set(year, month, dayOfMonth);

                        Calendar today = Calendar.getInstance();
                        Calendar tomorrow = (Calendar) today.clone();
                        tomorrow.add(Calendar.DAY_OF_MONTH, 1);

                        if (selectedCalendar.equals(today) || selectedCalendar.equals(tomorrow)) {
                            selectedDate = dayOfMonth + "/" + (month + 1) + "/" + year;
                            txtSelectedDate.setText(selectedDate);
                        } else {
                            Toast.makeText(this, "You can only select today or tomorrow!", Toast.LENGTH_SHORT).show();
                        }
                    }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));
            datePickerDialog.getDatePicker().setMinDate(calendar.getTimeInMillis());
            calendar.add(Calendar.DAY_OF_MONTH, 1);
            datePickerDialog.getDatePicker().setMaxDate(calendar.getTimeInMillis());
            datePickerDialog.show();
        });

        // Time Picker (1 or 2 hrs slot)
        btnSelectTime.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();
            TimePickerDialog timePickerDialog = new TimePickerDialog(this,
                    (view, hourOfDay, minute) -> {
                        int endHour = hourOfDay + 1; // Default 1-hour slot
                        if (hourOfDay + 2 <= 23) { // Allow 2-hour slot if possible
                            endHour = hourOfDay + 2;
                        }
                        selectedTime = hourOfDay + ":00 - " + endHour + ":00";
                        txtSelectedTime.setText(selectedTime);
                    }, calendar.get(Calendar.HOUR_OF_DAY), 0, true);
            timePickerDialog.show();
        });

        // Booking action
        btnBook.setOnClickListener(v -> {
            if (selectedAmenities.isEmpty() || selectedDate.isEmpty() || selectedTime.isEmpty()) {
                Toast.makeText(this, "Please select amenities, date, and time!", Toast.LENGTH_SHORT).show();
                return;
            }

            String userName = FirebaseAuth.getInstance().getCurrentUser().getDisplayName();
            DatabaseReference bookingRef = FirebaseDatabase.getInstance().getReference("Bookings").push();

            bookingRef.setValue(new FacilityBooking(selectedAmenities, userName, selectedDate, selectedTime))
                    .addOnSuccessListener(aVoid -> Toast.makeText(this, "Facility Booked!", Toast.LENGTH_SHORT).show())
                    .addOnFailureListener(e -> Toast.makeText(this, "Booking failed", Toast.LENGTH_SHORT).show());
        });
    }

    private void fetchAmenities() {
        databaseReference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                amenityList.clear();
                for (DataSnapshot dataSnapshot : snapshot.getChildren()) {
                    String amenity = dataSnapshot.getValue(String.class);
                    if (amenity != null) {
                        amenityList.add(amenity);
                    }
                }

                amenityAdapter = new AmenitiesAdapter(amenityList, FacilityBookingActivity.this::handleAmenitySelection);
                amenitiesRecyclerView.setAdapter(amenityAdapter);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(FacilityBookingActivity.this, "Error fetching amenities!", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void handleAmenitySelection(String amenity) {
        if (selectedAmenities.contains(amenity)) {
            selectedAmenities.remove(amenity);
        } else {
            if (selectedAmenities.size() < 3) {
                selectedAmenities.add(amenity);
            } else {
                Toast.makeText(this, "You can select up to 3 amenities only!", Toast.LENGTH_SHORT).show();
            }
        }
    }
}

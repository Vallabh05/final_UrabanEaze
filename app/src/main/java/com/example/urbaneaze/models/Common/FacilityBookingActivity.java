package com.example.urbaneaze.models.Common;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.urbaneaze.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.kizitonwose.calendar.core.CalendarDay;
import com.kizitonwose.calendar.view.CalendarView;
import com.kizitonwose.calendar.view.MonthDayBinder;
import com.kizitonwose.calendar.view.ViewContainer;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

public class FacilityBookingActivity extends AppCompatActivity {

    private CalendarView calendarView;
    private Spinner spinnerAmenities;
    private RecyclerView recyclerTimeSlots;
    private Button btnBook, btnCancel;

    public LocalDate selectedDate = null;
    private int selectedStartHour = -1, selectedEndHour = -1;

    private final List<FacilityBooking> bookingList = new ArrayList<>();
    private final List<TimeSlot> timeSlotList = new ArrayList<>();
    private TimeSlotAdapter timeSlotAdapter;

    private FirebaseDatabase database;
    private FirebaseAuth auth;

    private final String[] amenities = AmenityUtils.AMENITIES;

    private FacilityBooking selectedBookingToCancel = null;
    private String societyCode = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_facility_booking);

        calendarView = findViewById(R.id.calendarView);
        spinnerAmenities = findViewById(R.id.spinnerAmenities);
        recyclerTimeSlots = findViewById(R.id.recyclerTimeSlots);
        btnBook = findViewById(R.id.btnFacilityBook);
        btnCancel = findViewById(R.id.btnCancelBooking);

        database = FirebaseDatabase.getInstance();
        auth = FirebaseAuth.getInstance();

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, amenities);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerAmenities.setAdapter(adapter);

        setupCalendar();
        setupTimeSlotRecycler();

        selectedDate = LocalDate.now();
        loadBookingsForSelectedDateAndAmenity();

        spinnerAmenities.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                if (spinnerAmenities.getSelectedItem() != null && selectedDate != null) {
                    loadBookingsForSelectedDateAndAmenity();
                }
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        });

        btnBook.setOnClickListener(v -> bookFacility());
        btnCancel.setOnClickListener(v -> {
            Intent intent = new Intent(FacilityBookingActivity.this, OwnerBookingsActivity.class);
            startActivityForResult(intent, 1001);
        });    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1001) {
            // Booking might have been canceled, so reload bookings
            loadBookingsForSelectedDateAndAmenity();
        }
    }

    private void setupCalendar() {
        YearMonth currentMonth = YearMonth.now();
        LocalDate startDate = currentMonth.atDay(1).minusMonths(1);
        LocalDate endDate = currentMonth.atEndOfMonth().plusMonths(2);

        YearMonth startMonth = YearMonth.from(startDate);
        YearMonth endMonth = YearMonth.from(endDate);

        calendarView.setup(startMonth, endMonth, DayOfWeek.SUNDAY);
        calendarView.scrollToDate(LocalDate.now());

        calendarView.setDayBinder(new MonthDayBinder<DayViewContainer>() {
            @NonNull
            @Override
            public DayViewContainer create(@NonNull View view) {
                return new DayViewContainer(view); // Create the DayViewContainer
            }

            @Override
            public void bind(@NonNull DayViewContainer container, CalendarDay day) {
                // Disable past days
                if (day.getDate().isBefore(LocalDate.now())) {
                    container.itemView.setEnabled(false);  // Disable the day if it's in the past
                }

                // Bind the data and handle the selection
                container.bindData(day);

                // Handle day click event
                container.itemView.setOnClickListener(v -> {
                    if (selectedDate != null && selectedDate.equals(day.getDate())) {
                        selectedDate = null; // Deselect if it's already selected
                    } else {
                        selectedDate = day.getDate(); // Set as selected date
                    }
                    calendarView.notifyCalendarChanged();  // Update the calendar
                });
            }
        });
    }

    private void setupTimeSlotRecycler() {
        timeSlotAdapter = new TimeSlotAdapter(timeSlotList, (startHour, endHour) -> {
            selectedStartHour = startHour;
            selectedEndHour = endHour;
            recyclerTimeSlots.setHasFixedSize(true);  // Better performance

            selectedBookingToCancel = null;
            for (FacilityBooking booking : bookingList) {
                if (booking.getUserId().equals(auth.getUid()) &&
                        booking.getStartTime() == startHour &&
                        booking.getEndTime() == endHour) {
                    selectedBookingToCancel = booking;
                    break;
                }
            }
        });

        recyclerTimeSlots.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        recyclerTimeSlots.setAdapter(timeSlotAdapter);
    }

    private void loadBookingsForSelectedDateAndAmenity() {
        String amenity = spinnerAmenities.getSelectedItem().toString();
        String dateKey = selectedDate.toString();
        database.getReference("societies").child(societyCode)
                .child("facility_bookings").child(amenity).child(dateKey)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        bookingList.clear();
                        for (DataSnapshot data : snapshot.getChildren()) {
                            FacilityBooking booking = data.getValue(FacilityBooking.class);
                            if (booking != null) {
                                booking.setId(data.getKey());
                                bookingList.add(booking);
                            }
                        }
                        updateAvailableTimeSlots();
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Toast.makeText(FacilityBookingActivity.this, "Failed to load bookings.", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void fetchSocietyCodeFromFirebase() {
        FirebaseUser currentUser = auth.getCurrentUser();
        if (currentUser == null) {
            Log.e("TAG", "User not logged in!");
            return;
        }

        database.getReference("societies").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                for (DataSnapshot societySnapshot : snapshot.getChildren()) {
                    String adminId = societySnapshot.child("adminId").getValue(String.class);
                    if (adminId != null && adminId.equals(currentUser.getUid())) {
                        societyCode = societySnapshot.getKey(); // Get the society code

                        // Save the societyCode in SharedPreferences
                        SharedPreferences sharedPreferences = getSharedPreferences("UserSession", MODE_PRIVATE);
                        SharedPreferences.Editor editor = sharedPreferences.edit();
                        editor.putString("societyCode", societyCode);
                        editor.apply();

                        Log.d("TAG", "Fetched society code: " + societyCode);
                        return;
                    }
                }
                Log.e("TAG", "No society found for this admin.");
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("TAG", "Error fetching society code", error.toException());
            }
        });
    }


    private void updateAvailableTimeSlots() {
        timeSlotList.clear();
        LocalTime currentTime = LocalTime.now();
        for (int i = 6; i < 22; i++) {
            boolean isBooked = false;

            // Disable past time slots (already passed in real time)
            if (selectedDate.equals(LocalDate.now()) && i < currentTime.getHour()) {
                continue; // Skip adding past time slots for today's date
            }

            for (FacilityBooking booking : bookingList) {
                if (!(i + 1 <= booking.getStartTime() || i >= booking.getEndTime())) {
                    isBooked = true;
                    break;
                }
            }
            timeSlotList.add(new TimeSlot(i, i + 1, isBooked));
        }
        timeSlotAdapter.notifyDataSetChanged();
    }

    private void bookFacility() {
        if (selectedDate == null || selectedStartHour == -1 || selectedEndHour == -1) {
            Toast.makeText(this, "Please select a date and a time slot.", Toast.LENGTH_SHORT).show();
            return;
        }

        String userId = auth.getUid();
        if (userId == null) {
            Toast.makeText(this, "User not authenticated", Toast.LENGTH_SHORT).show();
            return;
        }

        database.getReference("Users").child(userId)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (!snapshot.exists()) {
                            Toast.makeText(FacilityBookingActivity.this, "User data not found", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        String userName = snapshot.child("name").getValue(String.class);
                        String societyCode = snapshot.child("societyCode").getValue(String.class);
                        String flatNumber = snapshot.child("flatNumber").getValue(String.class);
                        String amenity = spinnerAmenities.getSelectedItem().toString();
                        String dateKey = selectedDate.toString();

                        int userBookings = 0;
                        for (FacilityBooking booking : bookingList) {
                            if (booking.getUserId().equals(userId)) {
                                userBookings++;
                            }
                        }

                        if (userBookings >= 2) {
                            Toast.makeText(FacilityBookingActivity.this, "You can only book 2 slots per day.", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        FacilityBooking booking = new FacilityBooking(
                                userId,
                                userName != null ? userName : "Unknown",
                                amenity,
                                dateKey,
                                selectedStartHour,
                                selectedEndHour,
                                societyCode != null ? societyCode : "Unknown",
                                flatNumber != null ? flatNumber : "N/A"
                        );

                        String bookingId = database.getReference("facility_bookings").push().getKey();
                        booking.setId(bookingId);

                        database.getReference("facility_bookings")
                                .child(amenity)
                                .child(dateKey)
                                .child(bookingId)
                                .setValue(booking)
                                .addOnSuccessListener(unused -> {
                                    Toast.makeText(FacilityBookingActivity.this, "Facility booked successfully!", Toast.LENGTH_SHORT).show();
                                    loadBookingsForSelectedDateAndAmenity();
                                })
                                .addOnFailureListener(e -> Toast.makeText(FacilityBookingActivity.this, "Booking failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Toast.makeText(FacilityBookingActivity.this, "Failed to fetch user details", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private class DayViewContainer extends ViewContainer {
        public final View itemView;
        public final TextView dayText;

        public CalendarDay day;

        public DayViewContainer(@NonNull View view) {
            super(view);
            itemView = view; // This line is what fixes your issue
            dayText = view.findViewById(R.id.calendarDayText); // Replace with your actual TextView ID
        }

        void bindData(CalendarDay day) {
            this.day = day;
            dayText.setText(String.valueOf(day.getDate().getDayOfMonth()));

            if (selectedDate != null && selectedDate.equals(day.getDate())) {
                itemView.setBackgroundResource(R.drawable.selected_slot_bg); // optional highlight
            } else {
                itemView.setBackground(null); // reset background
            }
        }
    }



}

package com.example.urbaneaze.models.Common;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.urbaneaze.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.kizitonwose.calendar.core.CalendarDay;
import com.kizitonwose.calendar.view.CalendarView;
import com.kizitonwose.calendar.view.MonthDayBinder;
import com.kizitonwose.calendar.view.ViewContainer;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

public class FacilityBookingActivity extends AppCompatActivity {

    private CalendarView calendarView;
    private Spinner spinnerAmenities;
    private RecyclerView recyclerTimeSlots;
    private Button btnBook, btnCancel;

    private LocalDate selectedDate = null;
    private int selectedStartHour = -1, selectedEndHour = -1;

    private final List<FacilityBooking> bookingList = new ArrayList<>();
    private final List<TimeSlot> timeSlotList = new ArrayList<>();
    private TimeSlotAdapter timeSlotAdapter;

    private FirebaseDatabase database;
    private FirebaseAuth auth;

    private final String[] amenities = {
            "Gym", "Swimming Pool", "Clubhouse", "Community Hall", "Yoga Room", "Spa",
            "Indoor Games Room", "Tennis Court", "Basketball Court", "Badminton Court", "Jogging Track",
            "BBQ Area", "Movie Theater", "Banquet Hall", "Private Cinema", "Sky Lounge", "Infinity Pool",
            "Jacuzzi", "Sauna", "Steam Room", "Meditation Room", "Terrace Garden", "Event Plaza",
            "Workshop Room", "Cricket Pitch", "Mini Golf Course", "Climbing Wall", "Virtual Gaming Zone",
            "VR Room", "Gaming Arcade", "Community Kitchen", "Private Dining Area", "Music Room",
            "Dance Studio", "Art Studio", "Reading Room", "Observation Deck"
    };

    private FacilityBooking selectedBookingToCancel = null;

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
                if (selectedDate != null) {
                    loadBookingsForSelectedDateAndAmenity();
                }
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        });

        btnBook.setOnClickListener(v -> bookFacility());
        btnCancel.setOnClickListener(v -> cancelBooking());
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
                return new DayViewContainer(view);
            }

            @Override
            public void bind(@NonNull DayViewContainer container, CalendarDay day) {
                container.bind(day, selected -> {
                    selectedDate = selected;
                    loadBookingsForSelectedDateAndAmenity();
                    calendarView.notifyCalendarChanged();
                });
            }
        });
    }

    private void setupTimeSlotRecycler() {
        timeSlotAdapter = new TimeSlotAdapter(timeSlotList, (startHour, endHour) -> {
            selectedStartHour = startHour;
            selectedEndHour = endHour;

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

        database.getReference("facility_bookings").child(amenity).child(dateKey)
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

    private void updateAvailableTimeSlots() {
        timeSlotList.clear();
        for (int i = 6; i < 22; i++) {
            boolean isBooked = false;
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

    private void cancelBooking() {
        if (selectedBookingToCancel == null || selectedBookingToCancel.getId() == null) {
            Toast.makeText(this, "Please select a booking to cancel.", Toast.LENGTH_SHORT).show();
            return;
        }

        String amenity = selectedBookingToCancel.getAmenity();
        String dateKey = selectedBookingToCancel.getDate();
        String bookingId = selectedBookingToCancel.getId();

        database.getReference("facility_bookings")
                .child(amenity)
                .child(dateKey)
                .child(bookingId)
                .removeValue()
                .addOnSuccessListener(unused -> {
                    Toast.makeText(FacilityBookingActivity.this, "Selected booking cancelled.", Toast.LENGTH_SHORT).show();
                    selectedBookingToCancel = null;
                    loadBookingsForSelectedDateAndAmenity();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(FacilityBookingActivity.this, "Error cancelling booking.", Toast.LENGTH_SHORT).show();
                });
    }

    static class DayViewContainer extends ViewContainer {
        private final TextView textView;

        DayViewContainer(View view) {
            super(view);
            textView = view.findViewById(R.id.calendarDayText);
        }

        void bind(CalendarDay day, OnDateSelectedListener listener) {
            textView.setText(String.valueOf(day.getDate().getDayOfMonth()));

            if (day.getDate().equals(LocalDate.now())) {
                textView.setBackgroundResource(R.drawable.bg_day_today);
            } else if (day.getDate().equals(((FacilityBookingActivity) textView.getContext()).selectedDate)) {
                textView.setBackgroundResource(R.drawable.bg_slot_selected);
            } else {
                textView.setBackgroundResource(android.R.color.transparent);
            }

            textView.setOnClickListener(v -> {
                listener.onDateSelected(day.getDate());
            });
        }
    }

    interface OnDateSelectedListener {
        void onDateSelected(LocalDate date);
    }
}

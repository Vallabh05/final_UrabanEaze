    package com.example.urbaneaze.models.Common;

    import android.content.Intent;
    import android.os.Bundle;
    import android.view.View;
    import android.widget.*;

    import androidx.annotation.NonNull;
    import androidx.appcompat.app.AppCompatActivity;
    import androidx.recyclerview.widget.GridLayoutManager;
    import androidx.recyclerview.widget.RecyclerView;

    import com.example.urbaneaze.R;
    import com.google.firebase.auth.FirebaseAuth;
    import com.google.firebase.database.*;

    import java.text.SimpleDateFormat;
    import java.util.*;

    public class FacilityBookingActivity extends AppCompatActivity {

        private CalendarView calendarView;
        private Spinner spinnerAmenities;
        private RecyclerView recyclerView;
        private Button btnBook, btnCancel;
        private TimeSlotAdapter timeSlotAdapter;

        private final List<String> allSlots = new ArrayList<>();
        private final List<String> disabledSlots = new ArrayList<>();
        private final List<String> userSelectedSlots = new ArrayList<>();
        private final List<String> amenityList = new ArrayList<>();

        private String selectedDate;
        private String selectedAmenity;
        private String currentUserId;
        private String societyCode;
        private final Set<String> bookableAmenities = new HashSet<>(Arrays.asList(
                "Gym", "Swimming Pool", "Clubhouse", "Community Hall", "Yoga Room",
                "Spa", "Indoor Games Room", "Outdoor Sports Facilities", "Tennis Court",
                "Basketball Court", "Badminton Court", "Library", "Movie Theater",
                "Kid's Play Area", "Senior Citizen Zone", "Amphitheater", "Business Center",
                "Conference Room", "Co-working Space", "Lounge", "Guest Rooms",
                "Banquet Hall", "Private Cinema", "Sky Lounge", "Infinity Pool",
                "Jacuzzi", "Sauna", "Steam Room", "Meditation Room", "Workshop Room",
                "Adventure Park", "Cricket Pitch", "Golf Putting Green", "Mini Golf Course",
                "Climbing Wall", "Virtual Gaming Zone", "Gaming Arcade", "Music Room",
                "Dance Studio", "Art Studio", "Reading Room", "Community Kitchen",
                "Private Dining Area"
        ));

        private DatabaseReference bookingRef;
        private ValueEventListener bookingListener;

        @Override
        protected void onCreate(Bundle savedInstanceState) {
            super.onCreate(savedInstanceState);
            setContentView(R.layout.activity_facility_booking);

            calendarView = findViewById(R.id.calendarView);
            spinnerAmenities = findViewById(R.id.spinnerAmenities);
            recyclerView = findViewById(R.id.recyclerTimeSlots);
            btnBook = findViewById(R.id.btnFacilityBook);
            btnCancel = findViewById(R.id.btnCancelBooking);

            currentUserId = FirebaseAuth.getInstance().getUid();
            selectedDate = formatDate(calendarView.getDate());

            calendarView.setMinDate(System.currentTimeMillis()); // Disable past dates

            calendarView.setOnDateChangeListener((view, year, month, dayOfMonth) -> {
                Calendar cal = Calendar.getInstance();
                cal.set(year, month, dayOfMonth);
                selectedDate = formatDate(cal.getTimeInMillis());
                resetSlotSelection();
                setupRealtimeBookingListener();
            });

            initTimeSlots();
            setupAdapter();
            fetchUserInfo();

            btnBook.setOnClickListener(v -> {
                if (userSelectedSlots.isEmpty()) {
                    Toast.makeText(this, "Please select a time slot", Toast.LENGTH_SHORT).show();
                    return;
                }
                for (String slot : userSelectedSlots) {
                    bookSlot(slot);
                }
                resetSlotSelection();
            });

            btnCancel.setOnClickListener(v -> {
                startActivity(new Intent(this, UserBookingsActivity.class));
            });
        }

        private void fetchUserInfo() {
            DatabaseReference userRef = FirebaseDatabase.getInstance()
                    .getReference("Users")
                    .child(currentUserId);

            userRef.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    societyCode = snapshot.child("societyCode").getValue(String.class);
                    if (societyCode == null) {
                        Toast.makeText(FacilityBookingActivity.this, "User society code missing", Toast.LENGTH_SHORT).show();
                    } else {
                        loadAmenities();
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    Toast.makeText(FacilityBookingActivity.this, "Failed to fetch user data", Toast.LENGTH_SHORT).show();
                }
            });
        }

        private void loadAmenities() {
            DatabaseReference ref = FirebaseDatabase.getInstance()
                    .getReference("societies").child(societyCode).child("amenities");

            ref.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    amenityList.clear();
                    for (DataSnapshot snap : snapshot.getChildren()) {
                        String amenity = snap.getValue(String.class);
                        if (amenity != null && bookableAmenities.contains(amenity)) {
                            amenityList.add(amenity);
                        }
                    }

                    if (!amenityList.isEmpty()) {
                        ArrayAdapter<String> adapter = new ArrayAdapter<>(FacilityBookingActivity.this,
                                android.R.layout.simple_spinner_item, amenityList);
                        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                        spinnerAmenities.setAdapter(adapter);
                        selectedAmenity = amenityList.get(0);
                        setupRealtimeBookingListener();

                        spinnerAmenities.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                            @Override
                            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                                selectedAmenity = amenityList.get(position);
                                resetSlotSelection();
                                setupRealtimeBookingListener();
                            }

                            @Override
                            public void onNothingSelected(AdapterView<?> parent) {}
                        });
                    } else {
                        Toast.makeText(FacilityBookingActivity.this, "No bookable amenities found", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    Toast.makeText(FacilityBookingActivity.this, "Error loading amenities", Toast.LENGTH_SHORT).show();
                }
            });
        }


        private void initTimeSlots() {
            for (int i = 6; i <= 22; i++) {
                allSlots.add(String.format("%02d:00 - %02d:00", i, i + 1));
            }
        }

        private void setupAdapter() {
            timeSlotAdapter = new TimeSlotAdapter(this, allSlots, slot -> {
                if (disabledSlots.contains(slot)) return;

                if (userSelectedSlots.contains(slot)) {
                    userSelectedSlots.remove(slot);
                } else if (userSelectedSlots.size() < 2) {
                    userSelectedSlots.add(slot);
                } else {
                    Toast.makeText(this, "Only 2 slots allowed per day", Toast.LENGTH_SHORT).show();
                }
                timeSlotAdapter.setSelectedSlots(userSelectedSlots);
            });

            recyclerView.setLayoutManager(new GridLayoutManager(this, 2));
            recyclerView.setAdapter(timeSlotAdapter);
        }

        private void setupRealtimeBookingListener() {
            if (bookingListener != null && bookingRef != null) {
                bookingRef.removeEventListener(bookingListener);
            }

            bookingRef = FirebaseDatabase.getInstance()
                    .getReference("societies")
                    .child(societyCode)
                    .child("facility_bookings")
                    .child(selectedAmenity)
                    .child(selectedDate);

            bookingListener = bookingRef.addValueEventListener(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    disabledSlots.clear();
                    for (DataSnapshot snap : snapshot.getChildren()) {
                        FacilityBooking booking = snap.getValue(FacilityBooking.class);
                        if (booking != null) {
                            String slot = String.format("%02d:00 - %02d:00", booking.getStartTime(), booking.getEndTime());
                            disabledSlots.add(slot);
                        }
                    }
                    timeSlotAdapter.setDisabledSlots(disabledSlots);
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    Toast.makeText(FacilityBookingActivity.this, "Error loading slots", Toast.LENGTH_SHORT).show();
                }
            });
        }

        private void bookSlot(String slot) {
            int startHour = Integer.parseInt(slot.split(":")[0]);

            FacilityBooking booking = new FacilityBooking(
                    currentUserId,
                    FirebaseAuth.getInstance().getCurrentUser().getDisplayName(),
                    selectedAmenity,
                    selectedDate,
                    startHour,
                    startHour + 1,
                    societyCode,
                    ""
            );

            DatabaseReference ref = FirebaseDatabase.getInstance()
                    .getReference("societies")
                    .child(societyCode)
                    .child("facility_bookings")
                    .child(selectedAmenity)
                    .child(selectedDate)
                    .push();

            booking.setId(ref.getKey());

            ref.setValue(booking).addOnSuccessListener(aVoid ->
                    Toast.makeText(this, "Slot booked", Toast.LENGTH_SHORT).show()
            ).addOnFailureListener(e ->
                    Toast.makeText(this, "Booking failed", Toast.LENGTH_SHORT).show()
            );
        }

        private void resetSlotSelection() {
            userSelectedSlots.clear();
            disabledSlots.clear();
            timeSlotAdapter.setSelectedSlots(userSelectedSlots);
            timeSlotAdapter.setDisabledSlots(disabledSlots);
        }

        private String formatDate(long millis) {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            return sdf.format(new Date(millis));
        }

        @Override
        protected void onDestroy() {
            super.onDestroy();
            if (bookingRef != null && bookingListener != null) {
                bookingRef.removeEventListener(bookingListener);
            }
        }
    }

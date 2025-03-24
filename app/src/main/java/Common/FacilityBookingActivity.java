package Common;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.urbaneaze.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.*;

import java.text.SimpleDateFormat;
import java.util.*;

public class FacilityBookingActivity extends AppCompatActivity {

    private DatabaseReference usersRef, societyRef, bookingRef;
    private TextView txtFacilitySelectedDate, txtSelectedAmenities;
    private TimePicker startTimePicker, endTimePicker;
    private Button btnFacilityBook;
    private String userSocietyCode = "";
    private FirebaseAuth mAuth;
    private FirebaseUser currentUser;

    private final List<String> availableAmenities = new ArrayList<>();
    private final boolean[] selectedAmenities = new boolean[50];
    private final List<String> selectedAmenitiesList = new ArrayList<>();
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
        setContentView(com.example.urbaneaze.R.layout.activity_facility_booking);

        txtFacilitySelectedDate = findViewById(com.example.urbaneaze.R.id.txtFacilitySelectedDate);
        txtSelectedAmenities = findViewById(com.example.urbaneaze.R.id.txtSelectedAmenities);
        startTimePicker = findViewById(com.example.urbaneaze.R.id.startTimePicker);
        endTimePicker = findViewById(com.example.urbaneaze.R.id.endTimePicker);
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

        fetchUserSocietyCode();

        txtFacilitySelectedDate.setOnClickListener(v -> showDatePicker());
        txtSelectedAmenities.setOnClickListener(v -> showAmenitySelectionDialog());

        btnFacilityBook.setOnClickListener(v -> checkAmenityAvailability());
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

    private void showAmenitySelectionDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Select Amenities");

        builder.setMultiChoiceItems(availableAmenities.toArray(new String[0]), selectedAmenities, (dialog, which, isChecked) -> {
            if (isChecked) {
                selectedAmenitiesList.add(availableAmenities.get(which));
            } else {
                selectedAmenitiesList.remove(availableAmenities.get(which));
            }
        });

        builder.setPositiveButton("OK", (dialog, which) -> {
            txtSelectedAmenities.setText(selectedAmenitiesList.isEmpty() ? "Select Amenities" : String.join(", ", selectedAmenitiesList));
        });

        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void checkAmenityAvailability() {
        String selectedDate = txtFacilitySelectedDate.getText().toString();
        int startHour = startTimePicker.getHour();
        int endHour = endTimePicker.getHour();

        bookingRef.orderByChild("date").equalTo(selectedDate).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                for (DataSnapshot bookingSnapshot : snapshot.getChildren()) {
                    String bookedAmenity = bookingSnapshot.child("amenity").getValue(String.class);
                    int bookedStart = Integer.parseInt(bookingSnapshot.child("startTime").getValue(String.class));
                    int bookedEnd = Integer.parseInt(bookingSnapshot.child("endTime").getValue(String.class));

                    for (String amenity : selectedAmenitiesList) {
                        if (amenity.equals(bookedAmenity) && (startHour < bookedEnd && endHour > bookedStart)) {
                            Toast.makeText(FacilityBookingActivity.this, "Amenity " + bookedAmenity + " already booked for this slot!", Toast.LENGTH_SHORT).show();
                            return;
                        }
                    }
                }
                bookFacility(selectedDate, startHour, endHour);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(FacilityBookingActivity.this, "Error checking availability", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void bookFacility(String date, int startHour, int endHour) {
        for (String amenity : selectedAmenitiesList) {
            String bookingId = bookingRef.push().getKey();
            Map<String, Object> bookingData = new HashMap<>();
            bookingData.put("userId", currentUser.getUid());
            bookingData.put("userName", currentUser.getEmail());
            bookingData.put("date", date);
            bookingData.put("startTime", startHour);
            bookingData.put("endTime", endHour);
            bookingData.put("amenity", amenity);
            bookingData.put("societyCode", userSocietyCode);

            bookingRef.child(bookingId).setValue(bookingData);
        }

        Toast.makeText(this, "Booking Successful!", Toast.LENGTH_SHORT).show();
    }
}

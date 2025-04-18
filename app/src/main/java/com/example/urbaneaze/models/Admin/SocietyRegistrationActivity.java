package com.example.urbaneaze.models.Admin;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.urbaneaze.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.*;
import java.util.*;

import com.example.urbaneaze.models.Login.LoginActivity;

public class SocietyRegistrationActivity extends AppCompatActivity {

    private EditText societyNameField, addressField, numOfFlatsField;
    private TextView societyCodeField, contactPersonField, contactNumberField;
    private Button registerSocietyButton, addAmenityButton;
    private ProgressBar progressBar;
    private Spinner amenitiesSpinner;
    private ListView amenitiesListView;
    private ArrayAdapter<String> amenitiesAdapter;
    private List<String> amenitiesList = new ArrayList<>();
    private EditText flatNumberField;

    private FirebaseAuth mAuth;
    private DatabaseReference databaseReference;
    private String userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(com.example.urbaneaze.R.layout.society_registration);

        // Initialize Firebase
        mAuth = FirebaseAuth.getInstance();
        databaseReference = FirebaseDatabase.getInstance().getReference();

        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "You must be logged in to register a society.", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(SocietyRegistrationActivity.this, LoginActivity.class));
            finish();
            return;
        }
        userId = currentUser.getUid();

        DatabaseReference userRef = databaseReference.child("Users").child(userId);
        userRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists() && snapshot.hasChild("occupancy")) {
                    String occupancyType = snapshot.child("occupancy").getValue(String.class);
                    if (!"Owner".equalsIgnoreCase(occupancyType)) {
                        Toast.makeText(SocietyRegistrationActivity.this, "Only Owners can register a society!", Toast.LENGTH_LONG).show();
                        finish();
                    }

                    // Retrieve contact person name and number
                    if (snapshot.hasChild("name")) {
                        contactPersonField.setText(snapshot.child("name").getValue(String.class));
                    }
                    if (snapshot.hasChild("phone")) {
                        contactNumberField.setText(snapshot.child("phone").getValue(String.class));
                    }
                } else {
                    Toast.makeText(SocietyRegistrationActivity.this, "User data not found!", Toast.LENGTH_SHORT).show();
                    finish();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(SocietyRegistrationActivity.this, "Failed to fetch user data!", Toast.LENGTH_SHORT).show();
                finish();
            }
        });

        initializeUI();
    }

    private void initializeUI() {
        societyNameField = findViewById(com.example.urbaneaze.R.id.societyName);
        addressField = findViewById(com.example.urbaneaze.R.id.address);
        numOfFlatsField = findViewById(com.example.urbaneaze.R.id.numOfFlats);
        contactPersonField = findViewById(com.example.urbaneaze.R.id.contactPerson);
        contactNumberField = findViewById(com.example.urbaneaze.R.id.contactNumber);
        societyCodeField = findViewById(com.example.urbaneaze.R.id.societyCode);
        registerSocietyButton = findViewById(com.example.urbaneaze.R.id.registerButton);
        progressBar = findViewById(com.example.urbaneaze.R.id.progressBar);
        amenitiesSpinner = findViewById(com.example.urbaneaze.R.id.amenitiesSpinner);
        amenitiesListView = findViewById(com.example.urbaneaze.R.id.amenitiesListView);
        addAmenityButton = findViewById(R.id.addAmenityButton);
        flatNumberField = findViewById(R.id.flatNumber);


        String[] amenitiesOptions = {
                "Gym", "Swimming Pool", "Clubhouse", "Playground", "Security",
                "24/7 Water Supply", "Power Backup", "Elevator", "Parking Lot", "Visitor Parking",
                "CCTV Surveillance", "Fire Safety", "Community Hall", "Yoga Room", "Spa",
                "Indoor Games Room", "Outdoor Sports Facilities", "Tennis Court", "Basketball Court", "Badminton Court",
                "Jogging Track", "Cycling Track", "Landscaped Garden", "BBQ Area", "Pet Area",
                "Library", "Movie Theater", "Kid's Play Area", "Senior Citizen Zone", "Amphitheater",
                "Business Center", "Conference Room", "Co-working Space", "Lounge", "Reception Area",
                "Smart Home Automation", "Wi-Fi Zones", "Solar Power System", "Rainwater Harvesting", "Waste Management System",
                "Guest Rooms", "Laundry Facility", "Medical Center", "Pharmacy", "On-Site Grocery Store",
                "Car Wash Area", "Electric Vehicle Charging Station", "Valet Parking", "Concierge Service", "ATM",
                "Mini Mart", "Salon", "Beauty Spa", "Massage Center", "Daycare Center",
                "Music Room", "Dance Studio", "Art Studio", "Reading Room", "Banquet Hall",
                "Open Green Spaces", "Organic Garden", "Private Cinema", "Sky Lounge", "Infinity Pool",
                "Jacuzzi", "Sauna", "Steam Room", "Meditation Room", "Terrace Garden",
                "Event Plaza", "Workshop Room", "Bicycle Parking", "Tool Shed", "Hobby Room",
                "Adventure Park", "Cricket Pitch", "Golf Putting Green", "Mini Golf Course", "Climbing Wall",
                "Virtual Gaming Zone", "VR Room", "Gaming Arcade", "Community Kitchen", "Chef on Call",
                "Private Dining Area", "Courier Service", "Maintenance Staff", "Housekeeping Service", "Water Fountain",
                "Nature Trails", "Gazebo", "Walking Deck", "Sky Deck", "Observation Deck"
        };

        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, amenitiesOptions);
        amenitiesSpinner.setAdapter(spinnerAdapter);


        amenitiesAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, amenitiesList);
        amenitiesListView.setAdapter(amenitiesAdapter);
        setListViewHeightBasedOnChildren(amenitiesListView);


        addAmenityButton.setOnClickListener(v -> {
            String selectedAmenity = amenitiesSpinner.getSelectedItem().toString();
            if (!amenitiesList.contains(selectedAmenity)) {
                amenitiesList.add(selectedAmenity);
                amenitiesAdapter.notifyDataSetChanged();
            } else {
                Toast.makeText(this, "Amenity already added!", Toast.LENGTH_SHORT).show();
            }
        });

        String generatedSocietyCode = generateSocietyCode();
        societyCodeField.setText(generatedSocietyCode);
        registerSocietyButton.setOnClickListener(v -> registerSociety(generatedSocietyCode));
    }
    public static void setListViewHeightBasedOnChildren(ListView listView) {
        ListAdapter listAdapter = listView.getAdapter();
        if (listAdapter == null) {
            return;
        }

        int totalHeight = 0;
        for (int i = 0; i < listAdapter.getCount(); i++) {
            View listItem = listAdapter.getView(i, null, listView);
            listItem.measure(View.MeasureSpec.UNSPECIFIED, View.MeasureSpec.UNSPECIFIED);
            totalHeight += listItem.getMeasuredHeight();
        }

        ViewGroup.LayoutParams params = listView.getLayoutParams();
        params.height = totalHeight + (listView.getDividerHeight() * (listAdapter.getCount() - 1));
        listView.setLayoutParams(params);
        listView.requestLayout();
    }


    private String generateSocietyCode() {
        String characters = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        Random random = new Random();
        StringBuilder prefix = new StringBuilder();
        for (int i = 0; i < 3; i++) {
            prefix.append(characters.charAt(random.nextInt(characters.length())));
        }
        int number = random.nextInt(900) + 100;
        return prefix.toString() + number;
    }

    private void updateUserRole(String userId, String societyCode, String flatNumber) {
        DatabaseReference userRef = databaseReference.child("Users").child(userId);
        HashMap<String, Object> userData = new HashMap<>();
        userData.put("role", "admin");  // Set user as Admin
        userData.put("societyCode", societyCode);
        userData.put("flatNumber", flatNumber);

        userRef.updateChildren(userData).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                Toast.makeText(SocietyRegistrationActivity.this, "Society registered! You are now the Admin.", Toast.LENGTH_LONG).show();

                // Redirect to Admin Portal
                Intent intent = new Intent(SocietyRegistrationActivity.this, AdminDashboardActivity.class);
                intent.putExtra("societyCode", societyCode);
                startActivity(intent);
                finish();
            } else {
                Toast.makeText(SocietyRegistrationActivity.this, "Failed to update user role!", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void registerSociety(String societyCode) {
        String societyName = societyNameField.getText().toString().trim();
        String address = addressField.getText().toString().trim();
        String numOfFlats = numOfFlatsField.getText().toString().trim();
        String contactPerson = contactPersonField.getText().toString();
        String contactNumber = contactNumberField.getText().toString();
        String flatNumber = flatNumberField.getText().toString().trim();

        if (TextUtils.isEmpty(societyName) || TextUtils.isEmpty(address) || TextUtils.isEmpty(numOfFlats)
                || TextUtils.isEmpty(flatNumber)) {
            Toast.makeText(this, "Please fill all fields!", Toast.LENGTH_SHORT).show();
            return;
        }

        progressBar.setVisibility(View.VISIBLE);

        HashMap<String, Object> societyData = new HashMap<>();
        societyData.put("societyName", societyName);
        societyData.put("address", address);
        societyData.put("numOfFlats", numOfFlats);
        societyData.put("contactPerson", contactPerson);
        societyData.put("contactNumber", contactNumber);
        societyData.put("societyCode", societyCode);
        societyData.put("amenities", amenitiesList);
        societyData.put("adminId", userId);

        DatabaseReference societyRef = databaseReference.child("societies").child(societyCode);
        societyRef.setValue(societyData).addOnCompleteListener(task -> {
            progressBar.setVisibility(View.GONE);
            if (task.isSuccessful()) {

                // ✅ Add admin to members with flatNumber
                HashMap<String, Object> memberData = new HashMap<>();
                memberData.put("role", "admin");
                memberData.put("username", contactPerson);
                memberData.put("flatNumber", flatNumber);

                databaseReference.child("societies")
                        .child(societyCode)
                        .child("members")
                        .child(userId)
                        .setValue(memberData)
                        .addOnCompleteListener(memberTask -> {
                            if (memberTask.isSuccessful()) {

                                // ✅ Add flat owner entry
                                databaseReference.child("societies")
                                        .child(societyCode)
                                        .child("flats")
                                        .child(flatNumber)
                                        .setValue(contactPerson);

                                // ✅ Update user role + societyCode
                                updateUserRole(userId, societyCode, flatNumber);
                            } else {
                                Toast.makeText(this, "Failed to add admin to members!", Toast.LENGTH_SHORT).show();
                            }
                        });

            } else {
                Toast.makeText(this, "Failed to register society!", Toast.LENGTH_SHORT).show();
            }
        });
    }


}

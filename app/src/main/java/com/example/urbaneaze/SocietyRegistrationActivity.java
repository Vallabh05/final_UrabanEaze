package com.example.urbaneaze;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.UUID;

public class SocietyRegistrationActivity extends AppCompatActivity {
    private EditText societyName, address, numOfFlats, contactPerson, contactNumber;
    private TextView societyCode;
    private Spinner amenitiesSpinner;
    private ArrayList<String> selectedAmenities;
    private Button registerButton, addAmenityButton;
    private ArrayAdapter<String> amenitiesAdapter;
    private ListView amenitiesListView;
    private ProgressBar progressBar;

    private DatabaseReference databaseReference;

    private final String[] availableAmenities = {
            "Swimming Pool", "Gym", "Garden", "Club House", "Security",
            "CCTV Surveillance", "Tennis Court", "Basketball Court", "Community Hall", "Kids Play Area",
            "Jogging Track", "Library", "Yoga Room", "Guest Parking", "Power Backup",
            "Water Harvesting", "Fire Safety", "Intercom", "Lift", "Waste Disposal"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.society_registration);

        societyName = findViewById(R.id.societyName);
        address = findViewById(R.id.address);
        numOfFlats = findViewById(R.id.numOfFlats);
        contactPerson = findViewById(R.id.contactPerson);
        contactNumber = findViewById(R.id.contactNumber);
        societyCode = findViewById(R.id.societyCode);
        amenitiesSpinner = findViewById(R.id.amenitiesSpinner);
        addAmenityButton = findViewById(R.id.addAmenityButton);
        registerButton = findViewById(R.id.registerButton);
        amenitiesListView = findViewById(R.id.amenitiesListView);
        progressBar = findViewById(R.id.progressBar);

        // Initialize Firebase Database
        databaseReference = FirebaseDatabase.getInstance().getReference("Societies");

        // Generate unique society code
        societyCode.setText(UUID.randomUUID().toString().substring(0, 8));

        // Setup spinner for amenities selection
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, availableAmenities);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        amenitiesSpinner.setAdapter(spinnerAdapter);

        // Setup ListView for selected amenities
        selectedAmenities = new ArrayList<>();
        amenitiesAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, selectedAmenities);
        amenitiesListView.setAdapter(amenitiesAdapter);

        addAmenityButton.setOnClickListener(v -> {
            String selectedAmenity = amenitiesSpinner.getSelectedItem().toString();
            if (!selectedAmenities.contains(selectedAmenity)) {
                selectedAmenities.add(selectedAmenity);
                amenitiesAdapter.notifyDataSetChanged();
            }
        });

        registerButton.setOnClickListener(v -> registerSociety());
    }

    private void registerSociety() {
        String name = societyName.getText().toString().trim();
        String addr = address.getText().toString().trim();
        String flats = numOfFlats.getText().toString().trim();
        String contact = contactPerson.getText().toString().trim();
        String phone = contactNumber.getText().toString().trim();
        String code = societyCode.getText().toString().trim();

        if (TextUtils.isEmpty(name)) {
            societyName.setError("Enter Society Name");
            return;
        }
        if (TextUtils.isEmpty(addr)) {
            address.setError("Enter Address");
            return;
        }
        if (TextUtils.isEmpty(flats)) {
            numOfFlats.setError("Enter Number of Flats");
            return;
        }
        if (TextUtils.isEmpty(contact)) {
            contactPerson.setError("Enter Contact Person Name");
            return;
        }
        if (TextUtils.isEmpty(phone)) {
            contactNumber.setError("Enter Contact Number");
            return;
        }

        progressBar.setVisibility(View.VISIBLE);

        // Store society details in Firebase
        HashMap<String, Object> societyData = new HashMap<>();
        societyData.put("name", name);
        societyData.put("address", addr);
        societyData.put("numOfFlats", flats);
        societyData.put("contactPerson", contact);
        societyData.put("contactNumber", phone);
        societyData.put("amenities", selectedAmenities);

        databaseReference.child(code).setValue(societyData)
                .addOnSuccessListener(aVoid -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(SocietyRegistrationActivity.this, "Society Registered Successfully!", Toast.LENGTH_LONG).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(SocietyRegistrationActivity.this, "Failed to Register Society!", Toast.LENGTH_SHORT).show();
                });
    }
}

package com.example.urbaneaze;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.*;
import java.util.*;

public class SocietyRegistrationActivity extends AppCompatActivity {

    private EditText societyNameField, addressField, numOfFlatsField;
    private TextView societyCodeField, contactPersonField, contactNumberField;
    private Button registerSocietyButton, addAmenityButton;
    private ProgressBar progressBar;
    private Spinner amenitiesSpinner;
    private ListView amenitiesListView;
    private ArrayAdapter<String> amenitiesAdapter;
    private List<String> amenitiesList = new ArrayList<>();

    private FirebaseAuth mAuth;
    private DatabaseReference databaseReference;
    private String userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.society_registration);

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
        societyNameField = findViewById(R.id.societyName);
        addressField = findViewById(R.id.address);
        numOfFlatsField = findViewById(R.id.numOfFlats);
        contactPersonField = findViewById(R.id.contactPerson);
        contactNumberField = findViewById(R.id.contactNumber);
        societyCodeField = findViewById(R.id.societyCode);
        registerSocietyButton = findViewById(R.id.registerButton);
        progressBar = findViewById(R.id.progressBar);
        amenitiesSpinner = findViewById(R.id.amenitiesSpinner);
        amenitiesListView = findViewById(R.id.amenitiesListView);
        addAmenityButton = findViewById(R.id.addAmenityButton);

        String[] amenitiesOptions = {"Gym", "Swimming Pool", "Clubhouse", "Playground", "Security"};
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, amenitiesOptions);
        amenitiesSpinner.setAdapter(spinnerAdapter);

        amenitiesAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, amenitiesList);
        amenitiesListView.setAdapter(amenitiesAdapter);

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

    private void updateUserRole(String userId, String societyCode) {
        DatabaseReference userRef = databaseReference.child("Users").child(userId);
        HashMap<String, Object> userData = new HashMap<>();
        userData.put("role", "Admin");  // Set user as Admin
        userData.put("societyCode", societyCode);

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

        if (TextUtils.isEmpty(societyName) || TextUtils.isEmpty(address) || TextUtils.isEmpty(numOfFlats)) {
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
                updateUserRole(userId, societyCode);
            } else {
                Toast.makeText(this, "Failed to register society!", Toast.LENGTH_SHORT).show();
            }
        });
    }
}

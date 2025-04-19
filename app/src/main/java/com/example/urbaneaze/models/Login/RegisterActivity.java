package com.example.urbaneaze.models.Login;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.View;
import android.widget.*;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.urbaneaze.R;
import com.google.firebase.auth.*;
import com.google.firebase.database.*;

public class RegisterActivity extends AppCompatActivity {

    private EditText nameField, emailField, phoneField, passwordField, confirmPasswordField, carField;
    private RadioGroup occupancyToggle;
    private CheckBox carAvailableCheckbox;
    private LinearLayout carNumberContainer;
    private Button registerButton;

    private FirebaseAuth mAuth;
    private DatabaseReference databaseReference;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        // Initialize Firebase Auth and Database
        mAuth = FirebaseAuth.getInstance();
        databaseReference = FirebaseDatabase.getInstance().getReference("Users");

        // Hook views
        nameField = findViewById(R.id.nameField);
        emailField = findViewById(R.id.emailField);
        phoneField = findViewById(R.id.phoneField);
        passwordField = findViewById(R.id.passwordField);
        confirmPasswordField = findViewById(R.id.confirmPasswordField);
        carField = findViewById(R.id.carField);
        occupancyToggle = findViewById(R.id.occupancyToggle);
        carAvailableCheckbox = findViewById(R.id.carAvailableCheckbox);
        carNumberContainer = findViewById(R.id.carNumberContainer);
        registerButton = findViewById(R.id.registerButton);

        // Hide car field initially
        carNumberContainer.setVisibility(View.GONE);

        // Toggle car field visibility
        carAvailableCheckbox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            carNumberContainer.setVisibility(isChecked ? View.VISIBLE : View.GONE);
        });

        // Handle registration
        registerButton.setOnClickListener(v -> registerUser());
    }

    private void registerUser() {
        String name = nameField.getText().toString().trim();
        String email = emailField.getText().toString().trim();
        String phone = phoneField.getText().toString().trim();
        String password = passwordField.getText().toString().trim();
        String confirmPassword = confirmPasswordField.getText().toString().trim();

        // Handle car input
        String car = carAvailableCheckbox.isChecked()
                ? carField.getText().toString().trim().toUpperCase()
                : "NA"; // if not available, store "NA"

        // Input validations
        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(email) || TextUtils.isEmpty(phone)
                || TextUtils.isEmpty(password) || TextUtils.isEmpty(confirmPassword)) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        if (carAvailableCheckbox.isChecked() && TextUtils.isEmpty(car)) {
            Toast.makeText(this, "Please enter your car number", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(this, "Invalid email address", Toast.LENGTH_SHORT).show();
            return;
        }

        if (phone.length() != 10) {
            Toast.makeText(this, "Enter a valid 10-digit phone number", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!password.equals(confirmPassword)) {
            Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show();
            return;
        }

        // Validate car number only if checkbox is checked
        if (carAvailableCheckbox.isChecked()) {
            String carPattern = "^[A-Z]{2}[0-9]{2}[A-Z]{1,2}[0-9]{4}$";
            if (!car.matches(carPattern)) {
                Toast.makeText(this, "Enter a valid car number (e.g., MH12AB1234)", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        int selectedId = occupancyToggle.getCheckedRadioButtonId();
        if (selectedId == -1) {
            Toast.makeText(this, "Please select Owner or Tenant", Toast.LENGTH_SHORT).show();
            return;
        }

        String occupancy = ((RadioButton) findViewById(selectedId)).getText().toString();

        // Register user using Firebase Auth
        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser firebaseUser = mAuth.getCurrentUser();
                        if (firebaseUser != null) {
                            UserProfileChangeRequest profileUpdate = new UserProfileChangeRequest.Builder()
                                    .setDisplayName(name)
                                    .build();
                            firebaseUser.updateProfile(profileUpdate);

                            String userId = firebaseUser.getUid();
                            User newUser = new User(name, email, phone, occupancy, car);

                            databaseReference.child(userId).setValue(newUser)
                                    .addOnSuccessListener(unused -> {
                                        Toast.makeText(this, "Registered successfully!", Toast.LENGTH_SHORT).show();
                                        startActivity(new Intent(this, DashboardSelectionActivity.class));
                                        finish();
                                    })
                                    .addOnFailureListener(e ->
                                            Toast.makeText(this, "Database error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
                        }
                    } else {
                        Toast.makeText(this, "Registration failed: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }

    public static class User {
        public String name, email, phone, occupancy, car;

        public User() {} // Needed for Firebase

        public User(String name, String email, String phone, String occupancy, String car) {
            this.name = name;
            this.email = email;
            this.phone = phone;
            this.occupancy = occupancy;
            this.car = car;
        }
    }
}

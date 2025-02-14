package com.example.urbaneaze;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.HashMap;
import java.util.UUID;

public class RegisterActivity extends AppCompatActivity {

    private EditText nameField, emailField, phoneField, societyNameField, flatNoField, passwordField, confirmPasswordField;
    private Spinner roleSpinner;
    private Button registerButton;

    private FirebaseAuth mAuth;
    private DatabaseReference databaseReference;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        // Initialize Firebase
        mAuth = FirebaseAuth.getInstance();
        databaseReference = FirebaseDatabase.getInstance().getReference();

        // Initialize UI elements
        nameField = findViewById(R.id.nameField);
        emailField = findViewById(R.id.emailField);
        phoneField = findViewById(R.id.phoneField);
        societyNameField = findViewById(R.id.societyNameField);
        flatNoField = findViewById(R.id.flatNoField);
        passwordField = findViewById(R.id.passwordField);
        confirmPasswordField = findViewById(R.id.confirmPasswordField);
        registerButton = findViewById(R.id.registerButton);

        roleSpinner = findViewById(R.id.roleSpinner);
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this, R.array.user_roles, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        roleSpinner.setAdapter(adapter);

        registerButton.setOnClickListener(view -> registerUser());
    }

    private void registerUser() {
        String name = nameField.getText().toString().trim();
        String email = emailField.getText().toString().trim();
        String phone = phoneField.getText().toString().trim();
        String societyName = societyNameField.getText().toString().trim();
        String flatNo = flatNoField.getText().toString().trim();
        String password = passwordField.getText().toString().trim();
        String confirmPassword = confirmPasswordField.getText().toString().trim();
        String role = roleSpinner.getSelectedItem().toString();

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(email) || TextUtils.isEmpty(phone) ||
                TextUtils.isEmpty(societyName) || TextUtils.isEmpty(flatNo) || TextUtils.isEmpty(password) ||
                TextUtils.isEmpty(confirmPassword)) {
            Toast.makeText(this, "Please fill all fields!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!password.equals(confirmPassword)) {
            Toast.makeText(this, "Passwords do not match!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (password.length() < 6) {
            Toast.makeText(this, "Password must be at least 6 characters!", Toast.LENGTH_SHORT).show();
            return;
        }

        checkOrCreateSociety(societyName, (societyId) -> {
            mAuth.createUserWithEmailAndPassword(email, password)
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            FirebaseUser user = mAuth.getCurrentUser();
                            if (user != null) {
                                saveUserToDatabase(user.getUid(), name, email, phone, societyName, societyId, flatNo, role);
                            }
                        } else {
                            Exception e = task.getException();
                            Log.e("RegisterError", "Registration failed: " + (e != null ? e.getMessage() : "Unknown error"));
                            Toast.makeText(RegisterActivity.this, "Registration failed! " + (e != null ? e.getMessage() : ""), Toast.LENGTH_SHORT).show();
                        }
                    });
        });
    }

    private void checkOrCreateSociety(String societyName, SocietyIdCallback callback) {
        DatabaseReference societyRef = databaseReference.child("societies").child(societyName);

        societyRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    String societyId = snapshot.child("societyId").getValue(String.class);
                    callback.onSocietyIdReceived(societyId);
                } else {
                    String newSocietyId = UUID.randomUUID().toString();
                    HashMap<String, Object> societyData = new HashMap<>();
                    societyData.put("societyId", newSocietyId);

                    societyRef.setValue(societyData)
                            .addOnCompleteListener(task -> {
                                if (task.isSuccessful()) {
                                    callback.onSocietyIdReceived(newSocietyId);
                                } else {
                                    Toast.makeText(RegisterActivity.this, "Failed to create society!", Toast.LENGTH_SHORT).show();
                                }
                            });
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("FirebaseError", "Database error: " + error.getMessage());
                Toast.makeText(RegisterActivity.this, "Error checking society!", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void saveUserToDatabase(String userId, String name, String email, String phone, String societyName, String societyId, String flatNo, String role) {
        HashMap<String, Object> userData = new HashMap<>();
        userData.put("userId", userId);
        userData.put("name", name);
        userData.put("email", email);
        userData.put("phone", phone);
        userData.put("societyName", societyName);
        userData.put("societyId", societyId);
        userData.put("flatNo", flatNo);
        userData.put("role", role);

        databaseReference.child("users").child(userId).setValue(userData)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(RegisterActivity.this, "Registration successful!", Toast.LENGTH_SHORT).show();
                    } else {
                        Log.e("DatabaseError", "Failed to save user data!");
                        Toast.makeText(RegisterActivity.this, "Failed to save user data!", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    interface SocietyIdCallback {
        void onSocietyIdReceived(String societyId);
    }
}

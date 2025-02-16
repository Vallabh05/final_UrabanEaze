package com.example.urbaneaze;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class LoginActivity extends AppCompatActivity {

    private EditText emailField, passwordField;
    private Button loginButton,registerButton;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    private static final String TAG = "LoginActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Initialize Firebase Auth & Firestore
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Initialize UI elements
        emailField = findViewById(R.id.emailField);
        passwordField = findViewById(R.id.passwordField);
        loginButton = findViewById(R.id.loginButton);
        registerButton=findViewById(R.id.registerButton);

        registerButton.setOnClickListener(v ->
                startActivity(new Intent(LoginActivity.this, RegisterActivity.class))
        );

        // Check if user is already logged in
        checkUserSession();



        // Login button click listener
        loginButton.setOnClickListener(view -> loginUser());
    }

    private void checkUserSession() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            Log.d(TAG, "User already logged in: " + currentUser.getEmail());
            getUserRole(currentUser.getUid(), currentUser.getEmail());
        }
    }

    private void loginUser() {
        String email = emailField.getText().toString().trim();
        String password = passwordField.getText().toString().trim();

        // Input validation
        if (TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
            Toast.makeText(this, "Please enter email and password!", Toast.LENGTH_SHORT).show();
            return;
        }

        // Authenticate with Firebase
        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = mAuth.getCurrentUser();
                        if (user != null) {
                            Log.d(TAG, "Login successful: " + user.getUid());
                            Toast.makeText(LoginActivity.this, "Login Successful!", Toast.LENGTH_SHORT).show();

                            // Fetch user role from Firestore
                            getUserRole(user.getUid(), email);
                        }
                    } else {
                        Log.e(TAG, "Login failed: ", task.getException());
                        Toast.makeText(LoginActivity.this, "Login Failed! " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void getUserRole(String userId, String email) {
        db.collection("users").document(userId).get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        DocumentSnapshot document = task.getResult();
                        if (document.exists()) {
                            String role = document.getString("role");

                            if (role == null || role.trim().isEmpty()) {
                                Toast.makeText(this, "User role is missing!", Toast.LENGTH_SHORT).show();
                                Log.e(TAG, "User role is missing in Firestore.");
                                return;
                            }

                            role = role.toLowerCase().trim();  // Normalize role

                            Log.d(TAG, "User Role Retrieved: " + role);

                            // Save user session & role in SharedPreferences
                            SharedPreferences sharedPreferences = getSharedPreferences("UserSession", MODE_PRIVATE);
                            SharedPreferences.Editor editor = sharedPreferences.edit();
                            editor.putString("userEmail", email);
                            editor.putString("userRole", role);
                            editor.apply();

                            // Redirect based on role
                            Intent intent;
                            if (role.equals("admin")) {
                                intent = new Intent(LoginActivity.this, AdminDashboardActivity.class);
                            } else if (role.equals("member")) {
                                intent = new Intent(LoginActivity.this, MemberDashboardActivity.class);
                            } else {
                                Toast.makeText(this, "Invalid role assigned: " + role, Toast.LENGTH_SHORT).show();
                                Log.e(TAG, "Invalid role assigned: " + role);
                                return;
                            }

                            startActivity(intent);
                            finish();
                        } else {
                            Toast.makeText(this, "User role not found!", Toast.LENGTH_SHORT).show();
                            Log.e(TAG, "No Firestore document found for user: " + userId);
                        }
                    } else {
                        Toast.makeText(this, "Failed to fetch role!", Toast.LENGTH_SHORT).show();
                        Log.e(TAG, "Error getting role from Firestore", task.getException());
                    }
                });
    }
}

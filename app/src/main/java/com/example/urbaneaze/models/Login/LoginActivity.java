package com.example.urbaneaze.models.Login;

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

import com.example.urbaneaze.R;
import com.example.urbaneaze.models.Watchman.WatchmanDashboardActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import com.example.urbaneaze.models.Admin.AdminDashboardActivity;
import com.example.urbaneaze.models.Members.MemberDashboardActivity;

public class LoginActivity extends AppCompatActivity {

    private EditText emailField, passwordField;
    private Button loginButton, registerButton;
    private FirebaseAuth mAuth;
    private DatabaseReference databaseRef;

    private static final String TAG = "LoginActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Initialize UI elements
        emailField = findViewById(R.id.emailField);
        passwordField = findViewById(R.id.passwordField);
        loginButton = findViewById(R.id.loginButton);
        registerButton = findViewById(R.id.registerButton);

        // ✅ BUG-17 fix: clear stale session so a failed/previous login can't bleed into next login
        getSharedPreferences("UserSession", MODE_PRIVATE).edit().clear().apply();

        // Initialize Firebase
        mAuth = FirebaseAuth.getInstance();
        databaseRef = FirebaseDatabase.getInstance().getReference();

        registerButton.setOnClickListener(v -> startActivity(new Intent(LoginActivity.this, RegisterActivity.class)));

        // Login button click listener
        loginButton.setOnClickListener(view -> loginUser());
    }

    private void loginUser() {
        String email = emailField.getText().toString().trim();
        String password = passwordField.getText().toString().trim();

        if (TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
            Toast.makeText(this, "Please enter email and password!", Toast.LENGTH_SHORT).show();
            return;
        }

        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = mAuth.getCurrentUser();
                        if (user != null) {
                            Log.d(TAG, "Login successful: " + user.getUid());
                            Toast.makeText(LoginActivity.this, "Login Successful!", Toast.LENGTH_SHORT).show();

                            saveUserSession(user.getUid());
                            checkUserRole(user.getUid());
                        }
                    } else {
                        Log.e(TAG, "Login failed: ", task.getException());
                        Toast.makeText(LoginActivity.this, "Login Failed! " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void saveUserSession(String userId) {
        SharedPreferences sharedPreferences = getSharedPreferences("UserSession", MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString("userId", userId);
        editor.apply();
    }

    private void checkUserRole(String userId) {
        // ✅ BUG-07 fix: normalize to "Users" (capital U) — matches what RegisterActivity writes
        databaseRef.child("Users").child(userId).child("role")
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (snapshot.exists() && "admin".equalsIgnoreCase(snapshot.getValue(String.class))) {
                            Log.d(TAG, "User is an Admin.");
                            navigateToDashboard(AdminDashboardActivity.class);
                        } else {
                            checkIfUserIsMemberOrWatchman(userId);
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Log.e(TAG, "Error checking admin role", error.toException());
                    }
                });
    }

    private void checkIfUserIsMemberOrWatchman(String userId) {
        databaseRef.child("societies").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                boolean roleFound = false;

                for (DataSnapshot societySnapshot : snapshot.getChildren()) {
                    String societyId = societySnapshot.getKey();
                    DataSnapshot membersSnapshot = societySnapshot.child("members").child(userId);

                    if (membersSnapshot.exists()) {
                        String role = membersSnapshot.child("role").getValue(String.class);

                        Log.d(TAG, "User role found: " + role + " in society: " + societyId);

                        if ("member".equalsIgnoreCase(role) || "watchman".equalsIgnoreCase(role)) {
                            saveSocietyDataToSharedPreferences(societyId, role);
                            // Navigate to the appropriate dashboard based on the role
                            if ("member".equalsIgnoreCase(role)) {
                                navigateToDashboard(MemberDashboardActivity.class);
                            } else if ("watchman".equalsIgnoreCase(role)) {
                                navigateToDashboard(WatchmanDashboardActivity.class);
                            }

                            roleFound = true;
                            break;
                        }
                    }
                }

                if (!roleFound) {
                    navigateToDashboardSelection();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "Error checking user role in societies", error.toException());
            }
        });
    }

    private void saveSocietyDataToSharedPreferences(String societyCode, String role) {
        SharedPreferences sharedPreferences = getSharedPreferences("UserSession", MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString("societyCode", societyCode);
        editor.putString("role", role);
        editor.apply();
    }



    private void navigateToDashboard(Class<?> activityClass) {
        Intent intent = new Intent(LoginActivity.this, activityClass);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }

    private void navigateToDashboardSelection() {
        Intent intent = new Intent(LoginActivity.this, DashboardSelectionActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }
}
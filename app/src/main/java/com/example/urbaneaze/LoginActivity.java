package com.example.urbaneaze;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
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

public class LoginActivity extends AppCompatActivity {
    private EditText societyCodeInput, emailInput, passwordInput;
    private Button loginButton, registerButton;
    private FirebaseAuth auth;
    private DatabaseReference databaseReference;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        societyCodeInput = findViewById(R.id.societyCodeInput);
        emailInput = findViewById(R.id.emailInput);
        passwordInput = findViewById(R.id.passwordInput);
        loginButton = findViewById(R.id.loginButton);
        registerButton = findViewById(R.id.registerButton);
        progressBar = findViewById(R.id.progressBar);

        auth = FirebaseAuth.getInstance();
        databaseReference = FirebaseDatabase.getInstance().getReference("Societies");

        // Check if user is already logged in
        SharedPreferences sharedPreferences = getSharedPreferences("UserSession", MODE_PRIVATE);
        String savedEmail = sharedPreferences.getString("userEmail", null);
        if (savedEmail != null) {
            startActivity(new Intent(LoginActivity.this, Homepage.class));
            finish();
        }

        loginButton.setOnClickListener(v -> loginUser());
        registerButton.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, SocietyRegistrationActivity.class);
            startActivity(intent);
        });
    }

    private void loginUser() {
        String societyCode = societyCodeInput.getText().toString().trim();
        String email = emailInput.getText().toString().trim();
        String password = passwordInput.getText().toString().trim();

        if (TextUtils.isEmpty(societyCode)) {
            societyCodeInput.setError("Enter Society Code");
            return;
        }
        if (TextUtils.isEmpty(email)) {
            emailInput.setError("Enter Email");
            return;
        }
        if (TextUtils.isEmpty(password)) {
            passwordInput.setError("Enter Password");
            return;
        }

        progressBar.setVisibility(View.VISIBLE);

        // Verify Society Code from Firebase
        databaseReference.child(societyCode).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (!snapshot.exists()) {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(LoginActivity.this, "Invalid Society Code!", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Authenticate with Firebase Auth
                auth.signInWithEmailAndPassword(email, password)
                        .addOnCompleteListener(task -> {
                            progressBar.setVisibility(View.GONE);
                            if (task.isSuccessful()) {
                                FirebaseUser user = auth.getCurrentUser();
                                if (user != null) {
                                    Log.d("FirebaseAuth", "Login successful: " + user.getUid());
                                    Toast.makeText(LoginActivity.this, "Login Successful!", Toast.LENGTH_SHORT).show();

                                    // Save user session in SharedPreferences
                                    SharedPreferences sharedPreferences = getSharedPreferences("UserSession", MODE_PRIVATE);
                                    SharedPreferences.Editor editor = sharedPreferences.edit();
                                    editor.putString("userEmail", email);
                                    editor.putString("societyCode", societyCode);
                                    editor.apply();

                                    // Redirect to HomePage
                                    Intent intent = new Intent(LoginActivity.this, Homepage.class);
                                    intent.putExtra("SocietyCode", societyCode);
                                    startActivity(intent);
                                    finish();
                                }
                            } else {
                                Log.e("FirebaseAuth", "Login failed: ", task.getException());
                                Toast.makeText(LoginActivity.this, "Login Failed! " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                            }
                        });
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                progressBar.setVisibility(View.GONE);
                Log.e("FirebaseDB", "Database error: ", error.toException());
                Toast.makeText(LoginActivity.this, "Database Error!", Toast.LENGTH_SHORT).show();
            }
        });
    }
}

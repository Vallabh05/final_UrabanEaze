package com.example.urbaneaze.models.Login;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.urbaneaze.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import com.example.urbaneaze.models.Admin.AdminDashboardActivity;

public class CreateSocietyActivity extends AppCompatActivity {
    private EditText edtSocietyName;
    private Button btnCreateSociety;
    private FirebaseAuth auth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_society);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        edtSocietyName = findViewById(R.id.edtSocietyName);
        btnCreateSociety = findViewById(R.id.btnCreateSociety);

        btnCreateSociety.setOnClickListener(v -> createSociety());
    }

    private void createSociety() {
        String userId = auth.getCurrentUser().getUid();
        String societyName = edtSocietyName.getText().toString().trim();

        if (societyName.isEmpty()) {
            Toast.makeText(this, "Enter society name", Toast.LENGTH_SHORT).show();
            return;
        }

        String societyId = db.collection("societies").document().getId();

        // Create Society Document
        Map<String, Object> societyData = new HashMap<>();
        societyData.put("name", societyName);
        societyData.put("adminId", userId);
        societyData.put("members", Arrays.asList(userId));

        db.collection("societies").document(societyId).set(societyData)
                .addOnSuccessListener(aVoid -> Log.d("Firestore", "Society created"))
                .addOnFailureListener(e -> Log.e("Firestore", "Error creating society", e));

        // Assign User as Admin
        Map<String, Object> userData = new HashMap<>();
        userData.put("role", "admin");
        userData.put("societyId", societyId);

        db.collection("users").document(userId).update(userData)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Society Created!", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(this, AdminDashboardActivity.class));
                    finish();
                })
                .addOnFailureListener(e -> Log.e("Firestore", "Error updating user role", e));
    }
}

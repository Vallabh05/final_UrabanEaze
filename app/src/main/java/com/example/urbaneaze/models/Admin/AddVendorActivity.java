package com.example.urbaneaze.models.Admin;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.urbaneaze.R;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;
import java.util.Map;

public class AddVendorActivity extends AppCompatActivity {
    private EditText edtVendorName, edtVendorPhone, edtOccupation;
    private Button btnSaveVendor;
    private DatabaseReference vendorRef;
    private String societyCode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_vendor);

        edtVendorName = findViewById(R.id.edtVendorName);
        edtVendorPhone = findViewById(R.id.edtVendorPhone);
        edtOccupation = findViewById(R.id.edtOccupation);
        btnSaveVendor = findViewById(R.id.btnSaveVendor);

        // Get user info from SharedPreferences
        SharedPreferences sharedPreferences = getSharedPreferences("UserSession", Context.MODE_PRIVATE);
        societyCode = sharedPreferences.getString("societyCode", "");

        vendorRef = FirebaseDatabase.getInstance().getReference("societies").child(societyCode).child("Vendors");

        btnSaveVendor.setOnClickListener(v -> saveVendor());
    }

    private void saveVendor() {
        String name = edtVendorName.getText().toString().trim();
        String phone = edtVendorPhone.getText().toString().trim();
        String occupation = edtOccupation.getText().toString().trim();

        if (name.isEmpty() || phone.isEmpty() || occupation.isEmpty()) {
            Toast.makeText(this, "All fields are required", Toast.LENGTH_SHORT).show();
            return;
        }

        String vendorId = vendorRef.push().getKey();
        Map<String, String> vendorData = new HashMap<>();
        vendorData.put("name", name);
        vendorData.put("phone", phone);
        vendorData.put("occupation", occupation);

        vendorRef.child(vendorId).setValue(vendorData).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                Toast.makeText(this, "Vendor added", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Failed to add vendor", Toast.LENGTH_SHORT).show();
            }
        });
    }
}

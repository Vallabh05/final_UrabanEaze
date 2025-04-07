package com.example.urbaneaze.models.Watchman;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.urbaneaze.R;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class VisitorEntryActivity extends AppCompatActivity {

    EditText etVisitorName, etFlatNumber;
    Button btnSubmitVisitor;
    DatabaseReference visitorRef;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_visitor_entry);

        etVisitorName = findViewById(R.id.etVisitorName);
        etFlatNumber = findViewById(R.id.etFlatNumber);
        btnSubmitVisitor = findViewById(R.id.btnSubmitVisitor);

        visitorRef = FirebaseDatabase.getInstance().getReference("visitor_entries");

        btnSubmitVisitor.setOnClickListener(v -> submitVisitor());
    }

    private void submitVisitor() {
        String name = etVisitorName.getText().toString().trim();
        String flat = etFlatNumber.getText().toString().trim();
        String time = new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date());

        if (name.isEmpty() || flat.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        String id = visitorRef.push().getKey();
        Map<String, Object> visitorData = new HashMap<>();
        visitorData.put("visitorName", name);
        visitorData.put("flatNumber", flat);
        visitorData.put("timestamp", time);
        visitorData.put("status", "pending");

        if (id != null) {
            visitorRef.child(id).setValue(visitorData).addOnSuccessListener(unused -> {
                Toast.makeText(this, "Visitor entry submitted", Toast.LENGTH_SHORT).show();
                etVisitorName.setText("");
                etFlatNumber.setText("");
            }).addOnFailureListener(e -> {
                Toast.makeText(this, "Failed to save entry", Toast.LENGTH_SHORT).show();
            });
        }
    }
}

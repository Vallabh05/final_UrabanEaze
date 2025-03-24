package com.example.urbaneaze;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class SecurityReportsActivity extends AppCompatActivity {

    private static final String TAG = "SecurityReportsActivity";

    private EditText reportDescription;
    private Button submitReportButton;
    private DatabaseReference databaseRef;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_security_reports);

        // Initialize Firebase
        mAuth = FirebaseAuth.getInstance();
        databaseRef = FirebaseDatabase.getInstance().getReference("security_reports");

        // Initialize UI elements
        reportDescription = findViewById(R.id.reportDescription);
        submitReportButton = findViewById(R.id.submitReportButton);

        // Submit Report Button Click Listener
        submitReportButton.setOnClickListener(view -> submitSecurityReport());
    }

    private void submitSecurityReport() {
        String description = reportDescription.getText().toString().trim();

        if (description.isEmpty()) {
            Toast.makeText(this, "Please enter a report description", Toast.LENGTH_SHORT).show();
            return;
        }

        String reportId = databaseRef.push().getKey();
        String userId = mAuth.getCurrentUser() != null ? mAuth.getCurrentUser().getUid() : "Unknown User";

        String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());

        SecurityReport report = new SecurityReport(reportId, userId, description, timestamp);

        databaseRef.child(reportId).setValue(report)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(SecurityReportsActivity.this, "Report submitted successfully", Toast.LENGTH_SHORT).show();
                    reportDescription.setText(""); // Clear input field
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error submitting report", e);
                    Toast.makeText(SecurityReportsActivity.this, "Failed to submit report", Toast.LENGTH_SHORT).show();
                });
    }

    public static class SecurityReport {
        public String reportId;
        public String userId;
        public String description;
        public String timestamp;

        public SecurityReport() {
            // Default constructor required for Firebase
        }

        public SecurityReport(String reportId, String userId, String description, String timestamp) {
            this.reportId = reportId;
            this.userId = userId;
            this.description = description;
            this.timestamp = timestamp;
        }
    }
}

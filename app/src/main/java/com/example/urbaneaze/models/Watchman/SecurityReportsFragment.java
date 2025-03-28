package com.example.urbaneaze.models.Watchman;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.urbaneaze.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class SecurityReportsFragment extends Fragment {

    private static final String TAG = "SecurityReportsFragment";

    private EditText reportDescription;
    private Button submitReportButton;
    private DatabaseReference databaseRef;
    private FirebaseAuth mAuth;

    public SecurityReportsFragment() {
        // Required empty constructor
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_security_reports, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Initialize Firebase
        mAuth = FirebaseAuth.getInstance();
        databaseRef = FirebaseDatabase.getInstance().getReference("security_reports");

        // Initialize UI elements
        reportDescription = view.findViewById(R.id.reportDescription);
        submitReportButton = view.findViewById(R.id.submitReportButton);

        // Submit Report Button Click Listener
        submitReportButton.setOnClickListener(v -> submitSecurityReport());
    }

    private void submitSecurityReport() {
        String description = reportDescription.getText().toString().trim();

        if (description.isEmpty()) {
            Toast.makeText(requireContext(), "Please enter a report description", Toast.LENGTH_SHORT).show();
            return;
        }

        String reportId = databaseRef.push().getKey();
        String userId = mAuth.getCurrentUser() != null ? mAuth.getCurrentUser().getUid() : "Unknown User";

        String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());

        SecurityReport report = new SecurityReport(reportId, userId, description, timestamp);

        databaseRef.child(reportId).setValue(report)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(requireContext(), "Report submitted successfully", Toast.LENGTH_SHORT).show();
                    reportDescription.setText(""); // Clear input field
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error submitting report", e);
                    Toast.makeText(requireContext(), "Failed to submit report", Toast.LENGTH_SHORT).show();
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

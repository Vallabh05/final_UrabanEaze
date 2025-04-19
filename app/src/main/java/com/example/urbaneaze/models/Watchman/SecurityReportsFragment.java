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

    private EditText reportTitle, reportDescription;
    private Button submitReportButton;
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

        // Initialize UI elements
        reportTitle = view.findViewById(R.id.reportTitle);
        reportDescription = view.findViewById(R.id.reportDescription);
        submitReportButton = view.findViewById(R.id.submitReportButton);

        // Submit Report Button Click Listener
        submitReportButton.setOnClickListener(v -> submitSecurityReport());
    }

    private void submitSecurityReport() {
        String title = reportTitle.getText().toString().trim();
        String description = reportDescription.getText().toString().trim();

        if (title.isEmpty()) {
            Toast.makeText(requireContext(), "Please enter a title", Toast.LENGTH_SHORT).show();
            return;
        }

        if (description.isEmpty()) {
            Toast.makeText(requireContext(), "Please enter a report description", Toast.LENGTH_SHORT).show();
            return;
        }

        String userId = mAuth.getCurrentUser() != null ? mAuth.getCurrentUser().getUid() : null;

        if (userId == null) {
            Toast.makeText(requireContext(), "User not authenticated", Toast.LENGTH_SHORT).show();
            return;
        }

        DatabaseReference userRef = FirebaseDatabase.getInstance().getReference("Users").child(userId);

        userRef.get().addOnSuccessListener(snapshot -> {
            if (snapshot.exists()) {
                String societyCode = snapshot.child("societyCode").getValue(String.class);
                if (societyCode == null || societyCode.isEmpty()) {
                    Toast.makeText(requireContext(), "Society code not found", Toast.LENGTH_SHORT).show();
                    return;
                }

                String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());
                String reportId = FirebaseDatabase.getInstance()
                        .getReference("societies")
                        .child(societyCode)
                        .child("security_reports")
                        .push()
                        .getKey();

                SecurityReport report = new SecurityReport(reportId, userId, title, description, timestamp);

                FirebaseDatabase.getInstance()
                        .getReference("societies")
                        .child(societyCode)
                        .child("security_reports")
                        .child(reportId)
                        .setValue(report)
                        .addOnSuccessListener(aVoid -> {
                            Toast.makeText(requireContext(), "Report submitted successfully", Toast.LENGTH_SHORT).show();
                            reportTitle.setText("");
                            reportDescription.setText("");
                        })
                        .addOnFailureListener(e -> {
                            Log.e(TAG, "Error submitting report", e);
                            Toast.makeText(requireContext(), "Failed to submit report", Toast.LENGTH_SHORT).show();
                        });

            } else {
                Toast.makeText(requireContext(), "User data not found", Toast.LENGTH_SHORT).show();
            }
        }).addOnFailureListener(e -> {
            Log.e(TAG, "Failed to fetch user data", e);
            Toast.makeText(requireContext(), "Something went wrong", Toast.LENGTH_SHORT).show();
        });
    }

    // Updated model class with title
    public static class SecurityReport {
        public String reportId;
        public String userId;
        public String title;
        public String description;
        public String date;

        public SecurityReport() {
            // Default constructor required for Firebase
        }

        public SecurityReport(String reportId, String userId, String title, String description, String date) {
            this.reportId = reportId;
            this.userId = userId;
            this.title = title;
            this.description = description;
            this.date = date;
        }

        public String getReportId() { return reportId; }
        public String getUserId() { return userId; }
        public String getTitle() { return title; }
        public String getDescription() { return description; }
        public String getDate() { return date; }
    }
}

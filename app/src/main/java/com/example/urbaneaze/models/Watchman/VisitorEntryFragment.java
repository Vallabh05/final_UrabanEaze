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

public class VisitorEntryFragment extends Fragment {

    private static final String TAG = "VisitorEntryFragment";

    private EditText visitorNameField, visitorPhoneField, visitorPurposeField;
    private Button submitEntryButton;
    private DatabaseReference databaseRef;
    private FirebaseAuth mAuth;

    public VisitorEntryFragment() {
        // Required empty constructor
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_visitor_entry, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Initialize Firebase
        mAuth = FirebaseAuth.getInstance();
        databaseRef = FirebaseDatabase.getInstance().getReference("visitor_entries");

        // Initialize UI elements
        visitorNameField = view.findViewById(R.id.visitorNameField);
        visitorPhoneField = view.findViewById(R.id.visitorPhoneField);
        visitorPurposeField = view.findViewById(R.id.visitorPurposeField);
        submitEntryButton = view.findViewById(R.id.submitEntryButton);

        // Submit Entry Button Click Listener
        submitEntryButton.setOnClickListener(v -> submitVisitorEntry());
    }

    private void submitVisitorEntry() {
        String visitorName = visitorNameField.getText().toString().trim();
        String visitorPhone = visitorPhoneField.getText().toString().trim();
        String visitorPurpose = visitorPurposeField.getText().toString().trim();

        if (visitorName.isEmpty() || visitorPhone.isEmpty() || visitorPurpose.isEmpty()) {
            Toast.makeText(requireContext(), "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        String entryId = databaseRef.push().getKey();
        String watchmanId = mAuth.getCurrentUser() != null ? mAuth.getCurrentUser().getUid() : "Unknown User";

        String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());

        VisitorEntry entry = new VisitorEntry(entryId, watchmanId, visitorName, visitorPhone, visitorPurpose, timestamp);

        databaseRef.child(entryId).setValue(entry)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(requireContext(), "Visitor entry recorded", Toast.LENGTH_SHORT).show();
                    visitorNameField.setText("");
                    visitorPhoneField.setText("");
                    visitorPurposeField.setText("");
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error recording visitor entry", e);
                    Toast.makeText(requireContext(), "Failed to record entry", Toast.LENGTH_SHORT).show();
                });
    }

    public static class VisitorEntry {
        public String entryId;
        public String watchmanId;
        public String visitorName;
        public String visitorPhone;
        public String visitorPurpose;
        public String timestamp;

        public VisitorEntry() {
            // Default constructor required for Firebase
        }

        public VisitorEntry(String entryId, String watchmanId, String visitorName, String visitorPhone, String visitorPurpose, String timestamp) {
            this.entryId = entryId;
            this.watchmanId = watchmanId;
            this.visitorName = visitorName;
            this.visitorPhone = visitorPhone;
            this.visitorPurpose = visitorPurpose;
            this.timestamp = timestamp;
        }
    }
}

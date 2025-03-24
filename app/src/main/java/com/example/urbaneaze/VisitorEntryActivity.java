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

public class VisitorEntryActivity extends AppCompatActivity {

    private static final String TAG = "VisitorEntryActivity";

    private EditText visitorNameField, visitorPhoneField, visitorPurposeField;
    private Button submitEntryButton;
    private DatabaseReference databaseRef;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_visitor_entry);

        // Initialize Firebase
        mAuth = FirebaseAuth.getInstance();
        databaseRef = FirebaseDatabase.getInstance().getReference("visitor_entries");

        // Initialize UI elements
        visitorNameField = findViewById(R.id.visitorNameField);
        visitorPhoneField = findViewById(R.id.visitorPhoneField);
        visitorPurposeField = findViewById(R.id.visitorPurposeField);
        submitEntryButton = findViewById(R.id.submitEntryButton);

        // Submit Entry Button Click Listener
        submitEntryButton.setOnClickListener(view -> submitVisitorEntry());
    }

    private void submitVisitorEntry() {
        String visitorName = visitorNameField.getText().toString().trim();
        String visitorPhone = visitorPhoneField.getText().toString().trim();
        String visitorPurpose = visitorPurposeField.getText().toString().trim();

        if (visitorName.isEmpty() || visitorPhone.isEmpty() || visitorPurpose.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        String entryId = databaseRef.push().getKey();
        String watchmanId = mAuth.getCurrentUser() != null ? mAuth.getCurrentUser().getUid() : "Unknown User";

        String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());

        VisitorEntry entry = new VisitorEntry(entryId, watchmanId, visitorName, visitorPhone, visitorPurpose, timestamp);

        databaseRef.child(entryId).setValue(entry)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(VisitorEntryActivity.this, "Visitor entry recorded", Toast.LENGTH_SHORT).show();
                    visitorNameField.setText("");
                    visitorPhoneField.setText("");
                    visitorPurposeField.setText("");
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error recording visitor entry", e);
                    Toast.makeText(VisitorEntryActivity.this, "Failed to record entry", Toast.LENGTH_SHORT).show();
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

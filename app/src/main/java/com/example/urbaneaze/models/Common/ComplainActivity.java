package com.example.urbaneaze.models.Common;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.urbaneaze.R;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class ComplainActivity extends AppCompatActivity {

    private EditText editTextTitle, editTextMessage;
    private Button btnPostComplain;
    private LinearLayout complaintContainer;

    private String name, societyCode, flatNumber;
    private DatabaseReference complaintsRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_complain);

        // UI references
        editTextTitle = findViewById(R.id.editTextComplainTitle);
        editTextMessage = findViewById(R.id.editTextComplainMessage);
        btnPostComplain = findViewById(R.id.btnPostComplain);
        complaintContainer = findViewById(R.id.complaintContainer);

        // ✅ BUG-16 fix: read from UserPrefs first; fall back to UserSession (the authoritative store)
        SharedPreferences userPrefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        SharedPreferences userSession = getSharedPreferences("UserSession", MODE_PRIVATE);

        name = userPrefs.getString("name", "");
        if (name.isEmpty()) name = userSession.getString("name", "Unknown");

        flatNumber = userPrefs.getString("flatNumber", "");
        if (flatNumber.isEmpty()) flatNumber = userSession.getString("flatNumber", "Unknown");

        societyCode = userPrefs.getString("societyCode", "");
        if (societyCode.isEmpty()) societyCode = userSession.getString("societyCode", "");

        // Firebase reference
        complaintsRef = FirebaseDatabase.getInstance().getReference()
                .child("societies").child(societyCode).child("complains");

        // Log debug
        Log.d("ComplainDebug", "Name: " + name + ", Flat: " + flatNumber + ", Code: " + societyCode);

        // Load all complaints for the society
        loadAllComplaintsFromSociety();

        // Handle posting
        btnPostComplain.setOnClickListener(v -> postComplaint());
    }

    private void postComplaint() {
        String title = editTextTitle.getText().toString().trim();
        String message = editTextMessage.getText().toString().trim();

        if (title.isEmpty() || message.isEmpty()) {
            Toast.makeText(this, "Please fill in both fields", Toast.LENGTH_SHORT).show();
            return;
        }

        String timestamp = new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(new Date());

        Map<String, Object> complaint = new HashMap<>();
        complaint.put("name", name);
        complaint.put("flatNumber", flatNumber);
        complaint.put("title", title);
        complaint.put("message", message);
        complaint.put("timestamp", timestamp);

        complaintsRef.push().setValue(complaint).addOnSuccessListener(unused -> {
            Toast.makeText(this, "Complaint posted", Toast.LENGTH_SHORT).show();
            editTextTitle.setText("");
            editTextMessage.setText("");
            loadAllComplaintsFromSociety();
        }).addOnFailureListener(e -> {
            Toast.makeText(this, "Failed to post complaint", Toast.LENGTH_SHORT).show();
        });
    }

    private void loadAllComplaintsFromSociety() {
        complaintsRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                complaintContainer.removeAllViews(); // Clear old views
                if (snapshot.exists()) {
                    for (DataSnapshot snap : snapshot.getChildren()) {
                        String title = snap.child("title").getValue(String.class);
                        String message = snap.child("message").getValue(String.class);
                        String timestamp = snap.child("timestamp").getValue(String.class);
                        String postedName = snap.child("name").getValue(String.class);
                        String flat = snap.child("flatNumber").getValue(String.class);

                        View card = getLayoutInflater().inflate(R.layout.item_complaint, complaintContainer, false);

                        ((TextView) card.findViewById(R.id.textViewComplainUsername)).setText(postedName);
                        ((TextView) card.findViewById(R.id.textViewComplainFlat)).setText(" Flat No: " + flat);
                        ((TextView) card.findViewById(R.id.textViewComplainTimestamp)).setText(timestamp);
                        ((TextView) card.findViewById(R.id.textViewComplainTitle)).setText(title);
                        ((TextView) card.findViewById(R.id.textViewComplainMessage)).setText(message);

                        complaintContainer.addView(card);
                    }
                } else {
                    Toast.makeText(ComplainActivity.this, "No complaints found", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(ComplainActivity.this, "Error loading complaints", Toast.LENGTH_SHORT).show();
            }
        });
    }
}

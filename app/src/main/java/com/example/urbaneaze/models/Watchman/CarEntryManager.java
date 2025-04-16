package com.example.urbaneaze.models.Watchman;

import androidx.annotation.NonNull;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.HashMap;
import java.util.Map;

public class CarEntryManager {
    private final DatabaseReference rootRef = FirebaseDatabase.getInstance().getReference();

    public interface CarEntryCallback {
        void onComplete(boolean success, String message);
    }

    public void assignTagToCar(String societyCode, String rfidTag, String carNumber, String ownerName, CarEntryCallback callback) {
        Map<String, Object> data = new HashMap<>();
        data.put("carNumber", carNumber);
        data.put("ownerName", ownerName);

        rootRef.child("CarRFIDTags").child(societyCode).child(rfidTag)
                .setValue(data)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful())
                        callback.onComplete(true, "Tag assigned successfully.");
                    else
                        callback.onComplete(false, "Assignment failed.");
                });
    }

    public void removeTag(String societyCode, String rfidTag, CarEntryCallback callback) {
        rootRef.child("CarRFIDTags").child(societyCode).child(rfidTag)
                .removeValue()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful())
                        callback.onComplete(true, "Tag removed.");
                    else
                        callback.onComplete(false, "Failed to remove tag.");
                });
    }

    public void logEntry(String societyCode, String rfidTag) {
        rootRef.child("CarRFIDTags").child(societyCode).child(rfidTag)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (!snapshot.exists()) return;

                        String carNumber = snapshot.child("carNumber").getValue(String.class);
                        String ownerName = snapshot.child("ownerName").getValue(String.class);

                        CarEntry entry = new CarEntry(rfidTag, carNumber, ownerName, System.currentTimeMillis());

                        rootRef.child("CarEntryLogs").child(societyCode).push().setValue(entry);
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {}
                });
    }
}


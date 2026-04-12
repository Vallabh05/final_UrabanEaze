package com.example.urbaneaze.models.Common;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.widget.Toast;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class VisitorStatusReceiver extends BroadcastReceiver {

    private static final String TAG = "VisitorStatusReceiver";

    @Override
    public void onReceive(Context context, Intent intent) {
        String entryId = intent.getStringExtra("entryId");
        String status = intent.getStringExtra("status");
        String societyCode = intent.getStringExtra("societyCode");

        if (entryId == null || status == null || societyCode == null || societyCode.isEmpty()) {
            Log.e(TAG, "Missing required extras: entryId=" + entryId
                    + " status=" + status + " societyCode=" + societyCode);
            return;
        }

        // ✅ Correct path: societies/{societyCode}/visitorLogs/{entryId}/status
        DatabaseReference visitorRef = FirebaseDatabase.getInstance()
                .getReference("societies")
                .child(societyCode)
                .child("visitorLogs")
                .child(entryId);

        visitorRef.child("status").setValue(status)
                .addOnSuccessListener(aVoid ->
                        Toast.makeText(context, "Visitor " + status, Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Failed to update visitor status", e);
                    Toast.makeText(context, "Failed to update status", Toast.LENGTH_SHORT).show();
                });
    }
}

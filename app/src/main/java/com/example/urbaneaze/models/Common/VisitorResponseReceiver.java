package com.example.urbaneaze.models.Common;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.widget.Toast;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

/**
 * Legacy receiver kept for backward compatibility.
 * Primary visitor approve/deny now handled via VisitorStatusReceiver.
 */
public class VisitorResponseReceiver extends BroadcastReceiver {

    private static final String TAG = "VisitorResponseReceiver";

    @Override
    public void onReceive(Context context, Intent intent) {
        String visitorId = intent.getStringExtra("visitorId");
        String societyCode = intent.getStringExtra("societyCode");
        String action = intent.getAction();

        if (visitorId == null || action == null || societyCode == null) {
            Log.w(TAG, "Missing extras, ignoring intent");
            return;
        }

        // ✅ Correct path matching where watchman writes data
        DatabaseReference visitorRef = FirebaseDatabase.getInstance()
                .getReference("societies")
                .child(societyCode)
                .child("visitorLogs")
                .child(visitorId);

        switch (action) {
            case "APPROVE_VISITOR":
                visitorRef.child("status").setValue("approved");
                Toast.makeText(context, "Visitor Approved", Toast.LENGTH_SHORT).show();
                break;
            case "DENY_VISITOR":
                visitorRef.child("status").setValue("denied");
                Toast.makeText(context, "Visitor Denied", Toast.LENGTH_SHORT).show();
                break;
            default:
                Log.w(TAG, "Unknown action: " + action);
        }
    }
}

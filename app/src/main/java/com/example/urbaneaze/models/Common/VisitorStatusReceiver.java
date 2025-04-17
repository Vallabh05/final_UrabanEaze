package com.example.urbaneaze.models.Common;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.widget.Toast;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class VisitorStatusReceiver extends BroadcastReceiver {

    private DatabaseReference visitorRef;

    @Override
    public void onReceive(Context context, Intent intent) {
        String entryId = intent.getStringExtra("entryId");
        String status = intent.getStringExtra("status");

        if (entryId != null && status != null) {
            visitorRef = FirebaseDatabase.getInstance().getReference("visitor_entries").child(entryId);
            visitorRef.child("status").setValue(status)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(context, "Request " + status, Toast.LENGTH_SHORT).show();
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(context, "Failed to update status", Toast.LENGTH_SHORT).show();
                    });
        }
    }
}

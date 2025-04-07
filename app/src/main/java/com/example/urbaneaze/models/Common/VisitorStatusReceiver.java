package com.example.urbaneaze.models.Common;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.widget.Toast;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class VisitorStatusReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        String entryId = intent.getStringExtra("entryId");
        String status = intent.getStringExtra("status");

        if (entryId != null && status != null) {
            DatabaseReference ref = FirebaseDatabase.getInstance().getReference("visitor_entries");
            ref.child(entryId).child("status").setValue(status);
            Toast.makeText(context, "Visitor " + status, Toast.LENGTH_SHORT).show();
        }
    }
}
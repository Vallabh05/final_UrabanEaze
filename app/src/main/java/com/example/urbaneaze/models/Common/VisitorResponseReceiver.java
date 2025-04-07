// 📁 File: VisitorResponseReceiver.java (Place in com.example.urbaneaze.models.Common)
package com.example.urbaneaze.models.Common;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.widget.Toast;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class VisitorResponseReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        String visitorId = intent.getStringExtra("visitorId");
        String action = intent.getAction();

        if (visitorId == null || action == null) return;

        DatabaseReference visitorRef = FirebaseDatabase.getInstance()
                .getReference("visitor_entries")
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
        }
    }
}

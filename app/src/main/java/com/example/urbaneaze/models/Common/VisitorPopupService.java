package com.example.urbaneaze.models.Common;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.IBinder;
import android.telephony.PhoneNumberUtils;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;

import com.example.urbaneaze.R;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.HashSet;
import java.util.Set;

public class VisitorPopupService extends Service {

    private DatabaseReference visitorRef;
    private final Set<String> notifiedIds = new HashSet<>();
    private static final String CHANNEL_ID = "visitor_channel";

    @Override
    public void onCreate() {
        super.onCreate();
        visitorRef = FirebaseDatabase.getInstance().getReference("visitor_entries");
        createNotificationChannel();
        listenForVisitorEntries();
    }

    private void listenForVisitorEntries() {
        visitorRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                for (DataSnapshot entry : snapshot.getChildren()) {
                    String id = entry.getKey();
                    String status = String.valueOf(entry.child("status").getValue());

                    if ("pending".equals(status) && !notifiedIds.contains(id)) {
                        notifiedIds.add(id);
                        String visitorName = String.valueOf(entry.child("visitorName").getValue());
                        String flatNumber = String.valueOf(entry.child("flatNumber").getValue());
                        String time = String.valueOf(entry.child("timestamp").getValue());

                        showNotification(id, visitorName, flatNumber, time);
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
            }
        });
    }

    private void showNotification(String entryId, String visitorName, String flat, String time) {
        NotificationManager manager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);

        // Actions
        Intent approveIntent = new Intent(this, VisitorStatusReceiver.class);
        approveIntent.putExtra("entryId", entryId);
        approveIntent.putExtra("status", "approved");
        PendingIntent approvePending = PendingIntent.getBroadcast(this, entryId.hashCode(), approveIntent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        Intent denyIntent = new Intent(this, VisitorStatusReceiver.class);
        denyIntent.putExtra("entryId", entryId);
        denyIntent.putExtra("status", "denied");
        PendingIntent denyPending = PendingIntent.getBroadcast(this, entryId.hashCode() + 1, denyIntent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        Intent callIntent = new Intent(Intent.ACTION_DIAL);
        callIntent.setData(android.net.Uri.parse("tel:1234567890")); // dummy number
        PendingIntent callPending = PendingIntent.getActivity(this, entryId.hashCode() + 2, callIntent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentTitle("Visitor at your flat")
                .setContentText(visitorName + " at Flat: " + flat + " • Time: " + time)
                .addAction(R.drawable.ic_launcher_foreground, "Approve", approvePending)
                .addAction(R.drawable.ic_launcher_foreground, "Reject", denyPending)
                .addAction(R.drawable.ic_launcher_foreground, "Call Watchman", callPending)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true);

        manager.notify(entryId.hashCode(), builder.build());
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Visitor Notifications",
                    NotificationManager.IMPORTANCE_HIGH
            );
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}

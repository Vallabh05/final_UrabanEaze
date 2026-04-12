package com.example.urbaneaze.models.Common;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.IBinder;
import android.util.Log;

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
import java.util.Map;
import java.util.Set;

public class VisitorPopupService extends Service {

    private DatabaseReference visitorRef;
    private final Set<String> notifiedIds = new HashSet<>();
    private static final String CHANNEL_ID = "visitor_channel";
    private String currentFlat = "";
    // ✅ BUG-08 fix: store societyCode so it can be passed to VisitorStatusReceiver via intents
    private String societyCode = "";
    private static final String TAG = "VisitorPopupService";

    @Override
    public void onCreate() {
        super.onCreate();
        createNotificationChannel();

        SharedPreferences sharedPreferences = getSharedPreferences("UserSession", MODE_PRIVATE);

        societyCode = sharedPreferences.getString("societyCode", "");
        String userId = sharedPreferences.getString("userId", null);
        if (userId != null) {
            Log.d(TAG, "Retrieved userId: " + userId);

            DatabaseReference userRef = FirebaseDatabase.getInstance()
                    .getReference("Users")
                    .child(userId);

            userRef.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    currentFlat = String.valueOf(snapshot.child("flatNumber").getValue());
                    Log.d(TAG, "Fetched flat number from DB: " + currentFlat);

                    if (!currentFlat.isEmpty() && !societyCode.isEmpty()) {
                        // ✅ BUG-08 fix: listen to visitorLogs — the node watchman actually writes to
                        visitorRef = FirebaseDatabase.getInstance().getReference()
                                .child("societies").child(societyCode).child("visitorLogs");
                        listenForVisitorEntries();
                    } else {
                        Log.e(TAG, "Flat number or societyCode missing.");
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    Log.e(TAG, "Failed to fetch user flat number: " + error.getMessage());
                }
            });
        } else {
            Log.e(TAG, "User ID not found in SharedPreferences.");
        }
    }

    private void listenForVisitorEntries() {
        visitorRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                Log.d(TAG, "Data snapshot received: " + snapshot.getChildrenCount() + " entries found.");

                for (DataSnapshot entry : snapshot.getChildren()) {
                    String id = entry.getKey();
                    String status = String.valueOf(entry.child("status").getValue());
                    String flatNumber = String.valueOf(entry.child("flat").getValue());


                    Log.d(TAG, "Processing entry - ID: " + id + ", Status: " + status + ", Flat: " + flatNumber);

                    if ("Pending".equals(status) && !notifiedIds.contains(id) && currentFlat.equals(flatNumber)) {
                        notifiedIds.add(id);
                        // ✅ BUG-08 fix: VisitorRequest model field is "name" not "visitorName"
                        String visitorName = String.valueOf(entry.child("name").getValue());
                        String time = String.valueOf(entry.child("timestampString").getValue());

                        Log.d(TAG, "New visitor notification: " + visitorName + " at Flat: " + flatNumber + " Time: " + time);

                        showNotification(id, visitorName, flatNumber, time);
                    } else {
                        StringBuilder reason = new StringBuilder("Entry ignored - ID: " + id);

                        if (!"pending".equals(status)) {
                            reason.append(", Reason: Status is not 'pending' (").append(status).append(")");
                        }
                        if (notifiedIds.contains(id)) {
                            reason.append(", Reason: ID already notified");
                        }
                        if (!currentFlat.equals(flatNumber)) {
                            reason.append(", Reason: Flat number mismatch (Current: ").append(currentFlat)
                                    .append(", Entry: ").append(flatNumber).append(")");
                        }

                        Log.d(TAG, reason.toString());
                    }

                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "Database error: " + error.getMessage());
            }
        });
    }

    private void showNotification(String entryId, String visitorName, String flat, String time) {
        Log.d(TAG, "Displaying notification for visitor ID: " + entryId);

        NotificationManager manager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);

        // ✅ BUG-08 fix: pass societyCode so VisitorStatusReceiver resolves the correct DB path
        Intent approveIntent = new Intent(this, VisitorStatusReceiver.class);
        approveIntent.putExtra("entryId", entryId);
        approveIntent.putExtra("status", "approved");
        approveIntent.putExtra("societyCode", societyCode);
        PendingIntent approvePending = PendingIntent.getBroadcast(this, entryId.hashCode(), approveIntent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        Intent denyIntent = new Intent(this, VisitorStatusReceiver.class);
        denyIntent.putExtra("entryId", entryId);
        denyIntent.putExtra("status", "denied");
        denyIntent.putExtra("societyCode", societyCode);
        PendingIntent denyPending = PendingIntent.getBroadcast(this, entryId.hashCode() + 1, denyIntent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        Intent callIntent = new Intent(Intent.ACTION_DIAL);
        callIntent.setData(android.net.Uri.parse("tel:1234567890"));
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

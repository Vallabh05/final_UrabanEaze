package com.example.urbaneaze.models.Common;

import android.app.*;
import android.bluetooth.*;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.IBinder;
import android.util.Log;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;
import androidx.core.app.ActivityCompat;
import android.content.pm.PackageManager;
import android.Manifest;
import com.google.firebase.database.*;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class CarEntryService extends Service {

    private BluetoothAdapter bluetoothAdapter;
    private BluetoothSocket bluetoothSocket;
    private InputStream inputStream;
    private BluetoothDevice bluetoothDevice;

    private final Map<String, Long> lastScannedMap = new HashMap<>();
    private static final long DEBOUNCE_DURATION_MS = 10_000; // 10 seconds
    private final UUID HC05_UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB");

    private final DatabaseReference rootRef = FirebaseDatabase.getInstance().getReference();
    private String societyCode = "";

    private Thread readThread;

    @Override
    public void onCreate() {
        super.onCreate();
        // Ensure Bluetooth permissions are granted
        if (checkBluetoothPermissions()) {
            startForegroundService();
        } else {
            stopSelf();
            return;
        }
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        societyCode = intent.getStringExtra("societyCode");

        bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
        if (bluetoothAdapter != null && bluetoothAdapter.isEnabled()) {
            connectBluetoothAndRead();
        } else {
            Toast.makeText(this, "Bluetooth not available", Toast.LENGTH_SHORT).show();
            stopSelf();
        }

        return START_STICKY;
    }

    private void startForegroundService() {
        String channelId = "CarEntryChannel";
        String channelName = "Car Entry Service";

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    channelId, channelName, NotificationManager.IMPORTANCE_LOW
            );
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) manager.createNotificationChannel(channel);
        }

        Notification notification = new NotificationCompat.Builder(this, channelId)
                .setContentTitle("Car Entry Scanning")
                .setContentText("RFID reader is running...")
                .setSmallIcon(android.R.drawable.ic_menu_compass)
                .build();

        startForeground(1, notification);
    }

    private void connectBluetoothAndRead() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {

            Log.e("CarEntryService", "Missing BLUETOOTH_CONNECT permission");

            // Optional: notify user or send broadcast to activity to request permission
            stopSelf();
            return;
        }

        Set<BluetoothDevice> pairedDevices = bluetoothAdapter.getBondedDevices();
        for (BluetoothDevice device : pairedDevices) {
            if (device.getName() != null && device.getName().equalsIgnoreCase("HC-05")) {
                bluetoothDevice = device;
                break;
            }
        }

        if (bluetoothDevice == null) {
            stopSelf();
            return;
        }

        try {
            bluetoothSocket = bluetoothDevice.createRfcommSocketToServiceRecord(HC05_UUID);
            bluetoothSocket.connect();
            inputStream = bluetoothSocket.getInputStream();
            startReading();
        } catch (SecurityException se) {
            Log.e("CarEntryService", "Bluetooth permission denied", se);
            stopSelf();
        } catch (Exception e) {
            Log.e("CarEntryService", "Bluetooth connection failed", e);
            stopSelf();
        }
    }



    private void startReading() {
        readThread = new Thread(() -> {
            byte[] buffer = new byte[1024];
            int bytes;
            while (!Thread.currentThread().isInterrupted()) {
                try {
                    bytes = inputStream.read(buffer);
                    if (bytes > 0) {
                        String rfid = new String(buffer, 0, bytes).trim();
                        handleRFIDTag(rfid);
                    }
                } catch (Exception e) {
                    Log.e("CarEntryService", "Error reading data", e);
                    break;
                }
            }
        });
        readThread.start();
    }

    private void handleRFIDTag(String rfid) {
        long currentTime = System.currentTimeMillis();
        Long lastLoggedTime = lastScannedMap.get(rfid);

        if (lastLoggedTime != null && (currentTime - lastLoggedTime) < DEBOUNCE_DURATION_MS) {
            return;
        }

        DatabaseReference tagRef = rootRef.child("CarRFIDTags").child(societyCode).child(rfid);

        tagRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    String carNumber = snapshot.child("carNumber").getValue(String.class);
                    String ownerName = snapshot.child("ownerName").getValue(String.class);

                    Map<String, Object> logData = new HashMap<>();
                    logData.put("rfidTag", rfid);
                    logData.put("carNumber", carNumber);
                    logData.put("ownerName", ownerName);
                    logData.put("timestamp", currentTime);

                    rootRef.child("CarEntryLogs").child(societyCode).push().setValue(logData);
                    lastScannedMap.put(rfid, currentTime);
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                Log.e("CarEntryService", "Database error: " + error.getMessage());
            }
        });
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        try {
            if (bluetoothSocket != null) bluetoothSocket.close();
            if (readThread != null) readThread.interrupt();
        } catch (Exception e) {
            Log.e("CarEntryService", "Error closing resources", e);
        }
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    private boolean checkBluetoothPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            return ActivityCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED &&
                    ActivityCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_SCAN) == PackageManager.PERMISSION_GRANTED &&
                    ActivityCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_ADVERTISE) == PackageManager.PERMISSION_GRANTED;
        }
        return true;
    }

}

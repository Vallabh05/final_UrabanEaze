package com.example.urbaneaze.models.Watchman;

import static com.google.firebase.appcheck.internal.util.Logger.TAG;

import android.app.*;
import android.bluetooth.*;
import android.content.Intent;
import android.os.Binder;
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
    private final IBinder myBinder = new MyServiceBinder();

    private BluetoothAdapter bluetoothAdapter;
    private BluetoothSocket bluetoothSocket;
    private InputStream inputStream;
    private RfidChangeListener rfidChangeListener;
    public interface RfidChangeListener {
        void onRfidChanged(String newRfid);
    }

    private BluetoothDevice bluetoothDevice;
    public interface MyServiceInterface {
        String getRfid();
        void setRfid(String rfid);
        void registerRfidChangeListener(RfidChangeListener listener);
        void unregisterRfidChangeListener(RfidChangeListener listener);
    }
    @Override
    public IBinder onBind(Intent intent) {
        return myBinder;
    }


    public class MyServiceBinder extends Binder implements MyServiceInterface {
        private String rfid = "Rfid tag"; // Example variable

        @Override
        public String getRfid() {
            return rfid;
        }

        @Override
        public void setRfid(String rfid) {
            this.rfid = rfid;
            // Notify the listener if it's registered
            if (rfidChangeListener != null) {
                rfidChangeListener.onRfidChanged(rfid);
            }
        }

        @Override
        public void registerRfidChangeListener(RfidChangeListener listener) {
            rfidChangeListener = listener;
        }

        @Override
        public void unregisterRfidChangeListener(RfidChangeListener listener) {
            rfidChangeListener = null;
        }
    }

    private final Map<String, String> lastScannedMap = new HashMap<>();
    private static final long DEBOUNCE_DURATION_MS = 10_000; // 10 seconds
    private final UUID HC05_UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB");

    private final DatabaseReference rootRef = FirebaseDatabase.getInstance().getReference();
    private String societyCode = "";
    private MyServiceBinder obj = new MyServiceBinder();
    private StringBuilder rfidBuffer = new StringBuilder();
    private static final int FULL_TAG_LENGTH = 11;
    private Thread readThread;

    @Override
    public void onCreate() {
        super.onCreate();

        Log.d("CarEntryService", "Service created");

        // Ensure Bluetooth permissions are granted
        if (checkBluetoothPermissions()) {
            Log.d("CarEntryService", "Bluetooth permissions granted");
            startForegroundService();
        } else {
            Log.e("CarEntryService", "Bluetooth permissions not granted");
            stopSelf();
            return;
        }
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        Log.d(TAG, "Service started");

        if (intent == null) {
            Log.e(TAG, "Service started with null intent. Ignoring...");
            return START_STICKY; // Do not stop; just continue
        }

        societyCode = intent.getStringExtra("societyCode");
        Log.d("CarEntryService", "Service started for society code: " + societyCode);

        bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
        if (bluetoothAdapter != null && bluetoothAdapter.isEnabled()) {
            Log.d("CarEntryService", "Bluetooth is enabled, connecting to HC-05");
            connectBluetoothAndRead();
        } else {
            Log.e("CarEntryService", "Bluetooth not available or not enabled");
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
            stopSelf();
            return;
        }

        Set<BluetoothDevice> pairedDevices = bluetoothAdapter.getBondedDevices();
        for (BluetoothDevice device : pairedDevices) {
            if (device.getName() != null && device.getName().equalsIgnoreCase("HC-05")) {
                bluetoothDevice = device;
                Log.d("CarEntryService", "Found HC-05 device");
                break;
            }
        }

        if (bluetoothDevice == null) {
            Log.e("CarEntryService", "HC-05 device not found in paired devices");
            stopSelf();
            return;
        }

        try {
            bluetoothSocket = bluetoothDevice.createRfcommSocketToServiceRecord(HC05_UUID);
            bluetoothSocket.connect();
            inputStream = bluetoothSocket.getInputStream();
            Log.d("CarEntryService", "Connected to HC-05 device, starting to read");
            readRFIDData();
        } catch (SecurityException se) {
            Log.e("CarEntryService", "Bluetooth permission denied", se);
            stopSelf();
        } catch (Exception e) {
            Log.e("CarEntryService", "Bluetooth connection failed", e);
            stopSelf();
        }
    }


    private void readRFIDData() {
        readThread = new Thread(() -> {
            byte[] buffer = new byte[128]; // Use a smaller buffer
            int bytes;
            while (!Thread.currentThread().isInterrupted()) {
                try {
                    bytes = inputStream.read(buffer);
                    if (bytes > 0) {
                        String receivedData = new String(buffer, 0, bytes);
                        rfidBuffer.append(receivedData);

                        while (rfidBuffer.length() >= FULL_TAG_LENGTH) {
                            String possibleTag = rfidBuffer.substring(0, FULL_TAG_LENGTH).trim();
                            if (isValidTagFormat(possibleTag)) {
                                Log.d("CarEntryService", "Read full RFID tag: " + possibleTag);
                                ((MyServiceBinder) myBinder).setRfid(possibleTag);
                                handleRFIDTag(possibleTag);
                                rfidBuffer.delete(0, FULL_TAG_LENGTH);
                            } else {
                                rfidBuffer.delete(0, 1);
                            }
                        }
                    }
                } catch (Exception e) {
                    Log.e("CarEntryService", "Error reading data", e);
                    break;
                }
            }
        });
        readThread.start();
    }

    private boolean isValidTagFormat(String tag) {
        // Basic check for length and spaces in the expected positions
        if (tag.length() == FULL_TAG_LENGTH &&
                Character.isLetterOrDigit(tag.charAt(0)) && Character.isLetterOrDigit(tag.charAt(1)) &&
                tag.charAt(2) == ' ' &&
                Character.isLetterOrDigit(tag.charAt(3)) && Character.isLetterOrDigit(tag.charAt(4)) &&
                tag.charAt(5) == ' ' &&
                Character.isLetterOrDigit(tag.charAt(6)) && Character.isLetterOrDigit(tag.charAt(7)) &&
                tag.charAt(8) == ' ' &&
                Character.isLetterOrDigit(tag.charAt(9)) && Character.isLetterOrDigit(tag.charAt(10))) {
            return true;
        }
        return false;
    }

    private void handleRFIDTag(String rfid) {
        Log.d("CarEntryService", "Handling RFID tag: " + rfid);

        String currentTime = String.valueOf(System.currentTimeMillis());
        String lastLoggedTime = lastScannedMap.get(rfid);

        if (lastLoggedTime != null && (Long.parseLong(currentTime) - Long.parseLong(lastLoggedTime)) < DEBOUNCE_DURATION_MS) {
            Log.d("CarEntryService", "RFID tag scan debounced, ignoring.");
            return;
        }

        DatabaseReference tagRef = rootRef.child("societies").child(societyCode).child("CarRFIDTags").child(rfid);

        tagRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    String carNumber = snapshot.child("carNumber").getValue(String.class);
                    String ownerName = snapshot.child("ownerName").getValue(String.class);

                    Log.d("CarEntryService", "Car details found: " + carNumber + ", " + ownerName);

                    Map<String, Object> logData = new HashMap<>();
                    logData.put("rfidTag", rfid);
                    logData.put("carNumber", carNumber);
                    logData.put("ownerName", ownerName);
                    logData.put("timestamp", currentTime);

                    rootRef.child("societies").child(societyCode).child("carLogs")
                            .push().setValue(logData);

                    lastScannedMap.put(rfid, currentTime);
                    Log.d("CarEntryService", "Car entry log created.");
                } else {
                    Log.d("CarEntryService", "No data found for RFID tag: " + rfid);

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
        Log.d("CarEntryService", "Service destroyed");

        try {
            if (bluetoothSocket != null) bluetoothSocket.close();
            if (readThread != null) readThread.interrupt();
            Log.d("CarEntryService", "Bluetooth resources closed.");
        } catch (Exception e) {
            Log.e("CarEntryService", "Error closing resources", e);
        }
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

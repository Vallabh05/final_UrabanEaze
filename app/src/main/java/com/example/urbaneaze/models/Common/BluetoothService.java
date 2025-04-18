package com.example.urbaneaze.models.Common;

import android.Manifest;
import android.app.Service;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.IBinder;
import android.util.Log;

import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.UUID;

public class BluetoothService extends Service {

    private static final String TAG = "BluetoothService";
    private static final UUID MY_UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB"); // RFCOMM SPP UUID

    private BluetoothAdapter bluetoothAdapter;
    private boolean isConnected = false;

    @Override
    public void onCreate() {
        super.onCreate();
        bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();

        if (bluetoothAdapter == null) {
            Log.e(TAG, "Device does not support Bluetooth");
            stopSelf();
            return;
        }

        if (!checkBluetoothPermissions()) {
            Log.e(TAG, "Bluetooth permission not granted.");
            stopSelf();
            return;
        }

        if (!bluetoothAdapter.isEnabled()) {
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
                // TODO: Consider calling
                //    ActivityCompat#requestPermissions
                // here to request the missing permissions, and then overriding
                //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
                //                                          int[] grantResults)
                // to handle the case where the user grants the permission. See the documentation
                // for ActivityCompat#requestPermissions for more details.
                return;
            }
            bluetoothAdapter.enable();
        }

        // Start discovery and register receiver
        IntentFilter filter = new IntentFilter(BluetoothDevice.ACTION_FOUND);
        registerReceiver(bluetoothReceiver, filter);

        bluetoothAdapter.startDiscovery();
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        try {
            unregisterReceiver(bluetoothReceiver);
        } catch (IllegalArgumentException e) {
            Log.e(TAG, "Receiver not registered", e);
        }
    }

    private boolean checkBluetoothPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M &&
                ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            sendPermissionRequestBroadcast();
            return false;
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
                ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_SCAN) != PackageManager.PERMISSION_GRANTED) {
            sendPermissionRequestBroadcast();
            return false;
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                (ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED ||
                        ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_ADMIN) != PackageManager.PERMISSION_GRANTED)) {
            sendPermissionRequestBroadcast();
            return false;
        }

        return true;
    }

    private void sendPermissionRequestBroadcast() {
        Intent intent = new Intent("REQUEST_BLUETOOTH_PERMISSION");
        sendBroadcast(intent);
    }

    private final BroadcastReceiver bluetoothReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();

            if (BluetoothDevice.ACTION_FOUND.equals(action)) {
                BluetoothDevice device = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);

                if (ActivityCompat.checkSelfPermission(BluetoothService.this, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
                    return;
                }

                if (device != null && device.getName() != null && device.getName().equals("HC-05") && !isConnected) {
                    isConnected = true;
                    bluetoothAdapter.cancelDiscovery(); // Stop discovery once HC-05 is found
                    connectToDevice(device);
                }
            }
        }
    };

    private void connectToDevice(BluetoothDevice device) {
        new Thread(() -> {
            BluetoothSocket socket = null;
            try {
                if (ActivityCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
                    Log.e(TAG, "Bluetooth permission not granted.");
                    return;
                }

                Log.d(TAG, "Attempting to connect to HC-05...");
                socket = device.createRfcommSocketToServiceRecord(MY_UUID);
                socket.connect();

                Log.d(TAG, "Connected to HC-05.");

                InputStream inputStream = socket.getInputStream();
                BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));
                String line;

                while ((line = reader.readLine()) != null) {
                    Log.d(TAG, "Received line: " + line);  // Log the line received from HC-05

                    if (line.contains("RFID_TAG:")) {
                        String rfidTag = line.replace("RFID_TAG:", "").trim();
                        Log.d(TAG, "RFID tag detected: " + rfidTag);

                        // Send RFID tag broadcast
                        Intent rfidIntent = new Intent("RFID_TAG_RECEIVED");
                        rfidIntent.putExtra("rfid_tag", rfidTag);
                        sendBroadcast(rfidIntent);

                        break; // Optional: exit after one tag read
                    }
                }

            } catch (IOException e) {
                Log.e(TAG, "Bluetooth connection failed", e);
            } finally {
                try {
                    if (socket != null) socket.close();
                } catch (IOException e) {
                    Log.e(TAG, "Error closing Bluetooth socket", e);
                }
                stopSelf(); // Stop service after done
            }
        }).start();
    }

}

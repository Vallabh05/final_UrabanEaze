package com.example.urbaneaze.models.Watchman;

import static java.security.AccessController.getContext;

import android.Manifest;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.example.urbaneaze.R;
import com.google.firebase.database.*;

import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class CarEntryActivity extends AppCompatActivity {

    private EditText etRFID, etCarNumber, etOwnerName;
    private Button btnAssign, btnRemove;
    private final Map<String, Long> lastScannedMap = new HashMap<>();
    private static final long DEBOUNCE_DURATION_MS = 10_000; // 10 seconds
    private BluetoothAdapter bluetoothAdapter;
    private BluetoothSocket bluetoothSocket;
    private BluetoothDevice bluetoothDevice;
    private InputStream inputStream;
    private OutputStream outputStream;
    private TextView visitorFlatTextView;
    private List<String> flatNumbers = new ArrayList<>();
    private String selectedFlat = "";


    private static final int REQUEST_BLUETOOTH_PERMISSIONS = 101;
    private static final UUID HC05_UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB");

    private String societyCode;
    private final DatabaseReference rootRef = FirebaseDatabase.getInstance().getReference();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_car_entry);

        etRFID = findViewById(R.id.etRFID);
        etCarNumber = findViewById(R.id.etCarNumber);
        btnAssign = findViewById(R.id.btnAssign);
        btnRemove = findViewById(R.id.btnRemove);
        visitorFlatTextView = findViewById(R.id.visitorFlatTextView);
        visitorFlatTextView.setOnClickListener(v -> showFlatSelectionDialog());
        fetchFlatNumbers();  // Call this so data is ready


        // Get societyCode from SharedPreferences
        SharedPreferences sharedPreferences = getSharedPreferences("UserSession", MODE_PRIVATE);
        societyCode = sharedPreferences.getString("societyCode", "");

        bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
        if (bluetoothAdapter == null) {
            Toast.makeText(this, "Bluetooth not supported", Toast.LENGTH_SHORT).show();
            return;
        }

        checkBluetoothPermissions();

        btnAssign.setOnClickListener(v -> assignTag());
        btnRemove.setOnClickListener(v -> removeTag());
    }
    private void showFlatSelectionDialog() {
        if (flatNumbers.isEmpty()) {
            fetchFlatNumbers(); // Ensure data is fetched before showing
            new Handler().postDelayed(this::showFlatSelectionDialog, 1000); // Delay to wait for fetch
            return;
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_searchable_spinner, null);
        builder.setView(dialogView);

        EditText searchFlat = dialogView.findViewById(R.id.searchFlat);
        ListView flatListView = dialogView.findViewById(R.id.flatListView);

        ArrayAdapter<String> searchAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, flatNumbers);
        flatListView.setAdapter(searchAdapter);

        AlertDialog dialog = builder.create();
        dialog.show();

        searchFlat.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchAdapter.getFilter().filter(s);
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        flatListView.setOnItemClickListener((parent, view, position, id) -> {
            selectedFlat = searchAdapter.getItem(position);
            visitorFlatTextView.setText(selectedFlat);
            dialog.dismiss();
        });
    }

    private void fetchFlatNumbers() {
        SharedPreferences sharedPreferences = getSharedPreferences("UserSession", Context.MODE_PRIVATE);
        String societyCode = sharedPreferences.getString("societyCode", "");

        DatabaseReference databaseRef = FirebaseDatabase.getInstance().getReference();
        databaseRef.child("societies").child(societyCode).child("flats")
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        flatNumbers.clear();
                        for (DataSnapshot flatSnapshot : snapshot.getChildren()) {
                            String flatNumber = flatSnapshot.getValue(String.class);
                            if (flatNumber != null) flatNumbers.add(flatNumber);
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Toast.makeText(CarEntryActivity.this, "Failed to fetch flats", Toast.LENGTH_SHORT).show();
                    }
                });
    }


    private void checkBluetoothPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED ||
                    checkSelfPermission(Manifest.permission.BLUETOOTH_SCAN) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{
                        Manifest.permission.BLUETOOTH_CONNECT,
                        Manifest.permission.BLUETOOTH_SCAN
                }, REQUEST_BLUETOOTH_PERMISSIONS);
                return;
            }
        } else {
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                        REQUEST_BLUETOOTH_PERMISSIONS);
                return;
            }
        }

        if (!bluetoothAdapter.isEnabled()) {
            Intent enableBtIntent = new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE);
            startActivityForResult(enableBtIntent, 1);
        } else {
            startBluetoothConnection();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_BLUETOOTH_PERMISSIONS) {
            boolean allGranted = true;
            for (int result : grantResults) {
                if (result != PackageManager.PERMISSION_GRANTED) {
                    allGranted = false;
                    break;
                }
            }
            if (allGranted) {
                startBluetoothConnection();
            } else {
                Toast.makeText(this, "Bluetooth permissions required", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void startBluetoothConnection() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                    checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Bluetooth CONNECT permission denied", Toast.LENGTH_SHORT).show();
                return;
            }

            Set<BluetoothDevice> pairedDevices = bluetoothAdapter.getBondedDevices();
            if (pairedDevices == null || pairedDevices.isEmpty()) {
                Toast.makeText(this, "No paired devices found", Toast.LENGTH_SHORT).show();
                return;
            }

            for (BluetoothDevice device : pairedDevices) {
                try {
                    if (device.getName() != null && device.getName().equalsIgnoreCase("HC-05")) {
                        bluetoothDevice = device;
                        break;
                    }
                } catch (SecurityException e) {
                    Toast.makeText(this, "Permission denied to access device name", Toast.LENGTH_SHORT).show();
                    return;
                }
            }

            if (bluetoothDevice == null) {
                Toast.makeText(this, "HC-05 not found. Please pair the device first.", Toast.LENGTH_LONG).show();
                return;
            }

            try {
                bluetoothSocket = bluetoothDevice.createRfcommSocketToServiceRecord(HC05_UUID);
                bluetoothSocket.connect();
                inputStream = bluetoothSocket.getInputStream();
                outputStream = bluetoothSocket.getOutputStream();
                Toast.makeText(this, "Connected to HC-05", Toast.LENGTH_SHORT).show();
                readRFIDData();
            } catch (SecurityException e) {
                Toast.makeText(this, "Bluetooth connection permission denied", Toast.LENGTH_LONG).show();
            }

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Bluetooth connection failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }


    private void readRFIDData() {
        Thread thread = new Thread(() -> {
            StringBuilder rfidBuffer = new StringBuilder();
            int data;

            try {
                while (!Thread.currentThread().isInterrupted()) {
                    if (inputStream != null && (data = inputStream.read()) != -1) {
                        char c = (char) data;

                        if (c == '\n' || c == '\r') {
                            String rfid = rfidBuffer.toString().trim();
                            rfidBuffer.setLength(0); // clear buffer

                            if (!rfid.isEmpty()) {
                                runOnUiThread(() -> etRFID.setText(rfid));
                                handleRFIDTag(rfid);  // 👈 automatic log logic here
                            }
                        } else {
                            rfidBuffer.append(c);
                        }
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
        thread.start();
    }

    private void handleRFIDTag(String rfid) {
        long currentTime = System.currentTimeMillis();
        Long lastLoggedTime = lastScannedMap.get(rfid);

        if (lastLoggedTime != null && (currentTime - lastLoggedTime) < DEBOUNCE_DURATION_MS) {
            runOnUiThread(() -> Toast.makeText(CarEntryActivity.this, "Duplicate scan ignored", Toast.LENGTH_SHORT).show());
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
                    lastScannedMap.put(rfid, currentTime);  // ⏱️ update last logged time

                    runOnUiThread(() -> Toast.makeText(CarEntryActivity.this, "Entry Logged", Toast.LENGTH_SHORT).show());
                } else {
                    runOnUiThread(() -> Toast.makeText(CarEntryActivity.this, "Unregistered tag", Toast.LENGTH_SHORT).show());
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                runOnUiThread(() -> Toast.makeText(CarEntryActivity.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show());
            }
        });
    }




    private void assignTag() {
        String rfid = etRFID.getText().toString().trim();
        String carNumber = etCarNumber.getText().toString().trim();

        if (rfid.isEmpty() || carNumber.isEmpty()) {
            Toast.makeText(this, "RFID and Car Number are required", Toast.LENGTH_SHORT).show();
            return;
        }

        // Find member with this carNumber
        DatabaseReference membersRef = rootRef.child("Members").child(societyCode);
        membersRef.orderByChild("carNumber").equalTo(carNumber)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot snapshot) {
                        if (snapshot.exists()) {
                            for (DataSnapshot memberSnap : snapshot.getChildren()) {
                                String ownerName = memberSnap.child("name").getValue(String.class);

                                if (ownerName == null || ownerName.isEmpty()) {
                                    Toast.makeText(CarEntryActivity.this, "Owner name not found", Toast.LENGTH_SHORT).show();
                                    return;
                                }

                                DatabaseReference tagRef = rootRef.child("CarRFIDTags").child(societyCode).child(rfid);
                                tagRef.addListenerForSingleValueEvent(new ValueEventListener() {
                                    @Override
                                    public void onDataChange(DataSnapshot tagSnap) {
                                        if (tagSnap.exists()) {
                                            Toast.makeText(CarEntryActivity.this, "RFID already assigned to a car", Toast.LENGTH_SHORT).show();
                                        } else {
                                            Map<String, Object> data = new HashMap<>();
                                            data.put("carNumber", carNumber);
                                            data.put("ownerName", ownerName);

                                            tagRef.setValue(data).addOnCompleteListener(task -> {
                                                if (task.isSuccessful()) {
                                                    Toast.makeText(CarEntryActivity.this, "Tag assigned successfully", Toast.LENGTH_SHORT).show();
                                                    etOwnerName.setText(ownerName); // Optional: auto fill UI
                                                } else {
                                                    Toast.makeText(CarEntryActivity.this, "Failed to assign tag", Toast.LENGTH_SHORT).show();
                                                }
                                            });
                                        }
                                    }

                                    @Override
                                    public void onCancelled(DatabaseError error) {
                                        Toast.makeText(CarEntryActivity.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                                    }
                                });

                                break; // Stop after first match
                            }
                        } else {
                            Toast.makeText(CarEntryActivity.this, "No member found with this car number", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onCancelled(DatabaseError error) {
                        Toast.makeText(CarEntryActivity.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }


    private void removeTag() {
        String rfid = etRFID.getText().toString().trim();

        if (rfid.isEmpty()) {
            Toast.makeText(this, "Enter RFID to remove", Toast.LENGTH_SHORT).show();
            return;
        }

        rootRef.child("CarRFIDTags").child(societyCode).child(rfid).removeValue()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(this, "Tag removed", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "Failed to remove tag", Toast.LENGTH_SHORT).show();
                    }
                });
    }



    @Override
    protected void onDestroy() {
        super.onDestroy();
        try {
            if (bluetoothSocket != null) bluetoothSocket.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

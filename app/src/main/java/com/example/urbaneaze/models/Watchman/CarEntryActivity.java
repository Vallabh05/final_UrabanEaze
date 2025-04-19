

package com.example.urbaneaze.models.Watchman;


import android.bluetooth.BluetoothAdapter;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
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


import com.example.urbaneaze.R;
import com.google.firebase.database.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


public class CarEntryActivity extends AppCompatActivity implements CarEntryService.RfidChangeListener {
    private CarEntryService.MyServiceBinder serviceBinder;
    private boolean isServiceBound = false;
    private EditText etRFID, etCarNumber;
    private Button btnAssign, btnRemove;
    private BluetoothAdapter bluetoothAdapter;
    private TextView visitorFlatTextView;
    private List<String> flatNumbers = new ArrayList<>();
    private String selectedFlat = "";
    private String societyCode;
    private final DatabaseReference rootRef = FirebaseDatabase.getInstance().getReference();

    private ServiceConnection serviceConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            serviceBinder = (CarEntryService.MyServiceBinder) service;
            isServiceBound = true;
            serviceBinder.registerRfidChangeListener(CarEntryActivity.this); // Register the listener
            updateRfidDisplay(); // Initial display
        }


        @Override
        public void onServiceDisconnected(ComponentName name) {
            if (isServiceBound && serviceBinder != null) {
                serviceBinder.unregisterRfidChangeListener(CarEntryActivity.this); // Unregister
            }
            serviceBinder = null;
            isServiceBound = false;
        }
    };

    // NEW METHOD: To access the current RFID from the Activity
    public String getCurrentRfid() {
        if (isServiceBound && serviceBinder != null) {
            return serviceBinder.getRfid();
        }
        return null; // Or some default value indicating it's not available
    }


    private void updateRfidDisplay() {
        if (isServiceBound && serviceBinder != null) {
            String rfidValue = serviceBinder.getRfid();
            etRFID.setText(rfidValue);
        } else {
            etRFID.setText("RFID: Not Available (Service not bound)");
        }
    }

    @Override
    public void onRfidChanged(String newRfid) {
        // This method will be called by the service when the rfid changes
        runOnUiThread(() -> etRFID.setText(newRfid));
        // You might want to perform other actions here when the RFID changes
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (isServiceBound) {
            unbindService(serviceConnection);
            isServiceBound = false;
            serviceBinder = null;
        }
    }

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
        // Bind to the CarEntryService
        Intent intent = new Intent(this, CarEntryService.class);
        bindService(intent, serviceConnection, Context.BIND_AUTO_CREATE);
        updateRfidDisplay();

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
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchAdapter.getFilter().filter(s);
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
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

    private void assignTag() {
        String rfid = etRFID.getText().toString().trim();
        String carNumber = etCarNumber.getText().toString().trim().toUpperCase(); // ensure uppercase for matching

        if (rfid.isEmpty() || carNumber.isEmpty()) {
            Toast.makeText(this, "RFID and Car Number are required", Toast.LENGTH_SHORT).show();
            return;
        }

        DatabaseReference membersRef = rootRef.child("Users");
        membersRef.orderByChild("car").equalTo(carNumber)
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

                                DatabaseReference tagRef = rootRef.child("societies").child(societyCode).child("CarRFIDTags").child(rfid);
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

                                break; // process only first match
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

        rootRef.child("societies").child(societyCode).child("CarRFIDTags").child(rfid).removeValue()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(this, "Tag removed", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "Failed to remove tag", Toast.LENGTH_SHORT).show();
                    }
                });
    }

}
package com.example.urbaneaze.models.Common;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.urbaneaze.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class FlatCarLogsActivity extends AppCompatActivity {
    private static final String TAG = "FlatCarLogsActivity";

    private RecyclerView recyclerView;
    private CarLogAdapter adapter;
    private Spinner filterSpinner;

    private DatabaseReference dbRef;
    private FirebaseAuth auth;

    private String societyCode;
    private Map<String, List<CarLogModel>> groupedCarLogs;
    private List<CarLogModel> filteredLogs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_car_logs);

        recyclerView = findViewById(R.id.recyclerViewLogs);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        groupedCarLogs = new HashMap<>();
        filteredLogs = new ArrayList<>();
        adapter = new CarLogAdapter(filteredLogs);
        recyclerView.setAdapter(adapter);

        dbRef = FirebaseDatabase.getInstance().getReference();
        auth = FirebaseAuth.getInstance();

        // Get user info from SharedPreferences
        SharedPreferences sharedPreferences = getSharedPreferences("UserSession", Context.MODE_PRIVATE);
        societyCode = sharedPreferences.getString("societyCode", "");


        filterSpinner = findViewById(R.id.filterSpinner);
        ArrayAdapter<CharSequence> spinnerAdapter = ArrayAdapter.createFromResource(this,
                R.array.date_filters, android.R.layout.simple_spinner_item);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        filterSpinner.setAdapter(spinnerAdapter);

        filterSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                filterLogsByDate(position);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        loadFlatCarLogs();
    }

    private void loadFlatCarLogs() {
        String uid = auth.getCurrentUser().getUid();
        Log.d(TAG, "Current UID: " + uid);

        dbRef.child("Users").child(uid).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot userSnapshot) {
                if (userSnapshot.exists()) {
                    String flatNumber = userSnapshot.child("flatNumber").getValue(String.class);
                    Log.d(TAG, "Flat number: " + flatNumber);

                    if (flatNumber != null) {
                        dbRef.child("Users").addListenerForSingleValueEvent(new ValueEventListener() {
                            @Override
                            public void onDataChange(DataSnapshot allUsersSnapshot) {
                                Set<String> carNumbers = new HashSet<>();

                                for (DataSnapshot user : allUsersSnapshot.getChildren()) {
                                    String userFlat = user.child("flatNumber").getValue(String.class);
                                    if (flatNumber.equals(userFlat)) {
                                        String car = user.child("car").getValue(String.class);
                                        Log.d(TAG, "Car for flat " + flatNumber + ": " + car);
                                        if (car != null && !car.equalsIgnoreCase("NA") && !car.isEmpty()) {
                                            carNumbers.add(car);
                                        }
                                    }
                                }

                                Log.d(TAG, "Collected carNumbers: " + carNumbers);
                                if (!carNumbers.isEmpty()) {
                                    fetchLogsForCars(new ArrayList<>(carNumbers));
                                } else {
                                    Log.d(TAG, "No cars found for this flat.");
                                }
                            }

                            @Override
                            public void onCancelled(DatabaseError error) {
                                Log.e(TAG, "Error fetching users: ", error.toException());
                            }
                        });
                    }
                } else {
                    Log.d(TAG, "User not found in database");
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                Log.e(TAG, "Error fetching user: ", error.toException());
            }
        });
    }

    private void fetchLogsForCars(List<String> carNumbers) {
        dbRef.child("societies").child(societyCode).child("carLogs")
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot snapshot) {
                        groupedCarLogs.clear();
                        int matchedLogs = 0;

                        for (DataSnapshot logSnap : snapshot.getChildren()) {
                            CarLogModel log = logSnap.getValue(CarLogModel.class);
                            if (log != null && carNumbers.contains(log.getCarNumber())) {
                                Log.d(TAG, "Matched log: " + log.getCarNumber());

                                if (!groupedCarLogs.containsKey(log.getCarNumber())) {
                                    groupedCarLogs.put(log.getCarNumber(), new ArrayList<>());
                                }
                                groupedCarLogs.get(log.getCarNumber()).add(log);
                                matchedLogs++;
                            }
                        }

                        Log.d(TAG, "Total matched logs: " + matchedLogs);
                        filterLogsByDate(filterSpinner.getSelectedItemPosition());
                    }

                    @Override
                    public void onCancelled(DatabaseError error) {
                        Log.e(TAG, "Error fetching logs: ", error.toException());
                    }
                });
    }

    private void filterLogsByDate(int filterPosition) {
        filteredLogs.clear();
        long currentTime = System.currentTimeMillis();
        long filterTime = 0;

        switch (filterPosition) {
            case 1: filterTime = currentTime - 86400000; break; // Today
            case 2: filterTime = currentTime - (7 * 86400000); break; // This week
            default: filterTime = 0; break; // All time
        }

        int added = 0;
        for (String carNumber : groupedCarLogs.keySet()) {
            List<CarLogModel> logs = groupedCarLogs.get(carNumber);
            for (CarLogModel log : logs) {
                try {
                    long logTime = Long.parseLong(log.getTimestamp());
                    if (filterTime == 0 || logTime >= filterTime) {
                        filteredLogs.add(log);
                        added++;
                    }
                } catch (NumberFormatException e) {
                    Log.e(TAG, "Invalid timestamp: " + log.getTimestamp(), e);
                }
            }
        }

        Log.d(TAG, "Filtered logs added: " + added);
        adapter.notifyDataSetChanged();
    }
}

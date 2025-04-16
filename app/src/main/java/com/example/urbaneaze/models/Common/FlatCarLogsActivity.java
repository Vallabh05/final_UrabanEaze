package com.example.urbaneaze.models.Common;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.urbaneaze.R;
import com.example.urbaneaze.models.Common.CarLogAdapter;
import com.example.urbaneaze.models.Common.CarLogModel;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class FlatCarLogsActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private CarLogAdapter adapter;
    private Map<String, List<CarLogModel>> groupedCarLogs; // Grouping by car number
    private FirebaseFirestore db;
    private FirebaseAuth auth;
    private String societyName;
    private Spinner filterSpinner;
    private List<CarLogModel> filteredLogs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_car_logs);

        recyclerView = findViewById(R.id.recyclerViewLogs);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        groupedCarLogs = new HashMap<>();
        filteredLogs = new ArrayList<>();
        adapter = new CarLogAdapter(filteredLogs); // Use the filtered logs for display
        recyclerView.setAdapter(adapter);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        societyName = getIntent().getStringExtra("societyName");

        // Spinner for filter selection
        filterSpinner = findViewById(R.id.filterSpinner);
        ArrayAdapter<CharSequence> spinnerAdapter = ArrayAdapter.createFromResource(this,
                R.array.date_filters, android.R.layout.simple_spinner_item);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        filterSpinner.setAdapter(spinnerAdapter);

        filterSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parentView, View selectedItemView, int position, long id) {
                filterLogsByDate(position);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parentView) {}
        });

        loadFlatCarLogs();
    }

    private void loadFlatCarLogs() {
        String uid = auth.getCurrentUser().getUid();

        db.collection("Users").document(uid).get().addOnSuccessListener(userDoc -> {
            if (userDoc.exists()) {
                String flatNumber = userDoc.getString("flatNumber");
                if (flatNumber != null) {
                    // Get all users with the same flat number
                    db.collection("Users")
                            .whereEqualTo("flatNumber", flatNumber)
                            .get()
                            .addOnSuccessListener(querySnapshots -> {
                                Set<String> carNumbers = new HashSet<>();
                                for (DocumentSnapshot doc : querySnapshots) {
                                    String carNumber = doc.getString("carNumber");
                                    if (carNumber != null && !carNumber.isEmpty()) {
                                        carNumbers.add(carNumber);
                                    }
                                }

                                if (!carNumbers.isEmpty()) {
                                    fetchLogsForCars(new ArrayList<>(carNumbers));
                                }
                            });
                }
            }
        });
    }

    private void fetchLogsForCars(List<String> carNumbers) {
        db.collection("CarLogs").document(societyName).collection("Logs")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    groupedCarLogs.clear();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        CarLogModel log = doc.toObject(CarLogModel.class);
                        if (carNumbers.contains(log.getCarNumber())) {
                            // Group logs by car number
                            if (!groupedCarLogs.containsKey(log.getCarNumber())) {
                                groupedCarLogs.put(log.getCarNumber(), new ArrayList<>());
                            }
                            groupedCarLogs.get(log.getCarNumber()).add(log);
                        }
                    }
                    filterLogsByDate(filterSpinner.getSelectedItemPosition()); // Apply filter
                });
    }

    // Filter logs based on the selected filter
    private void filterLogsByDate(int filterPosition) {
        filteredLogs.clear();
        long currentTime = System.currentTimeMillis();
        long filterTime = 0;

        switch (filterPosition) {
            case 1: // Today
                filterTime = currentTime - 86400000; // 24 hours in milliseconds
                break;
            case 2: // This Week
                filterTime = currentTime - (7 * 86400000); // 7 days in milliseconds
                break;
            default: // All Time (no filtering)
                filterTime = 0;
                break;
        }

        for (String carNumber : groupedCarLogs.keySet()) {
            List<CarLogModel> logs = groupedCarLogs.get(carNumber);
            for (CarLogModel log : logs) {
                long logTime;
                try {
                    logTime = Long.parseLong(log.getTimestamp());
                    if (filterTime == 0 || logTime >= filterTime) {
                        filteredLogs.add(log);
                    }
                } catch (NumberFormatException e) {
                    e.printStackTrace(); // or log it
                }

            }
        }
        adapter.notifyDataSetChanged();
    }
}

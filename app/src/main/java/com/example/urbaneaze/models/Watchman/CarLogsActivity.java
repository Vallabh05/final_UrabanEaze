package com.example.urbaneaze.models.Watchman;

import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.urbaneaze.R;
import com.example.urbaneaze.models.Common.CarLogAdapter;
import com.example.urbaneaze.models.Common.CarLogModel;
import com.google.firebase.database.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CarLogsActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private CarLogAdapter adapter;
    private List<CarLogModel> carLogList;
    private DatabaseReference dbRef;
    private String societyCode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_car_logs);

        recyclerView = findViewById(R.id.recyclerViewLogs);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        carLogList = new ArrayList<>();
        adapter = new CarLogAdapter(carLogList);
        recyclerView.setAdapter(adapter);

        dbRef = FirebaseDatabase.getInstance().getReference();

        societyCode = getIntent().getStringExtra("societyCode");

        if (societyCode == null) {
            Toast.makeText(this, "No society code provided", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        fetchAllLogs(); // ✅ Always show all logs for watchman
    }

    private void fetchAllLogs() {
        dbRef.child("societies").child(societyCode).child("carLogs")
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        carLogList.clear();
                        for (DataSnapshot logSnap : snapshot.getChildren()) {
                            CarLogModel log = logSnap.getValue(CarLogModel.class);
                            if (log != null) carLogList.add(log);
                        }

                        Log.d("CarLogsActivity", "Total logs loaded: " + carLogList.size());
                        sortAndDisplayLogs();
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Log.e("CarLogsActivity", "Error fetching logs: " + error.getMessage());
                    }
                });
    }

    private void sortAndDisplayLogs() {
        try {
            Collections.sort(carLogList, (l1, l2) -> {
                long t1 = Long.parseLong(l1.getTimestamp());
                long t2 = Long.parseLong(l2.getTimestamp());
                return Long.compare(t2, t1); // Newest first
            });
        } catch (Exception e) {
            Log.e("CarLogsActivity", "Error sorting logs", e);
        }

        adapter.notifyDataSetChanged();
    }
}

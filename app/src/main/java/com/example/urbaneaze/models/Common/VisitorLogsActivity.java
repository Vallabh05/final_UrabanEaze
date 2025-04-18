package com.example.urbaneaze.models.Common;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.urbaneaze.R;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class VisitorLogsActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private VisitorLogAdapter adapter;
    private List<VisitorRequest> visitorLogs = new ArrayList<>();
    private String societyCode;
    private String userRole;
    private String userFlat;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_visitor_logs);

        recyclerView = findViewById(R.id.logsRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Get user info from SharedPreferences
        SharedPreferences sharedPreferences = getSharedPreferences("UserSession", Context.MODE_PRIVATE);
        societyCode = sharedPreferences.getString("societyCode", "");
        userRole = sharedPreferences.getString("role", "");
        userFlat = sharedPreferences.getString("flatNumber", "");

        // Initialize adapter
        adapter = new VisitorLogAdapter(this, visitorLogs);
        recyclerView.setAdapter(adapter);

        // Load visitor logs from Firebase
        loadVisitorLogs();
    }

    private void loadVisitorLogs() {
        if (societyCode == null || societyCode.isEmpty()) {
            Log.e("VisitorLogsActivity", "Society code is empty, unable to load logs.");
            return;
        }

        DatabaseReference ref = FirebaseDatabase.getInstance().getReference()
                .child("societies").child(societyCode).child("visitorLogs");

        ref.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                visitorLogs.clear();

                if (snapshot.exists()) {
                    for (DataSnapshot snap : snapshot.getChildren()) {
                        VisitorRequest visitor = snap.getValue(VisitorRequest.class);
                        if (visitor != null) {
                            if ("watchman".equals(userRole) ||
                                    (userFlat != null && userFlat.equals(visitor.getFlat()))) {
                                visitorLogs.add(visitor);
                            }
                        }
                    }
                } else {
                    Log.w("VisitorLogsActivity", "No logs found for this society.");
                }

                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("VisitorLogsActivity", "Error loading logs: " + error.getMessage());
            }
        });
    }
}

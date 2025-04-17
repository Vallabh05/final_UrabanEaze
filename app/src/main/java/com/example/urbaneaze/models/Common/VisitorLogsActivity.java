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
import com.example.urbaneaze.models.Common.VisitorAdapter;
import com.example.urbaneaze.models.Common.VisitorRequest;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class VisitorLogsActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private VisitorAdapter adapter;
    private List<VisitorRequest> visitorLogs = new ArrayList<>();
    private String societyCode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_visitor_logs);

        recyclerView = findViewById(R.id.logsRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Get societyCode from SharedPreferences
        SharedPreferences sharedPreferences = getSharedPreferences("UserSession", Context.MODE_PRIVATE);
        societyCode = sharedPreferences.getString("societyCode", "");

        adapter = new VisitorAdapter(this, visitorLogs);
        recyclerView.setAdapter(adapter);

        loadVisitorLogs();
    }

    private void loadVisitorLogs() {
        if (societyCode == null || societyCode.isEmpty()) return;

        DatabaseReference ref = FirebaseDatabase.getInstance().getReference()
                .child("societies").child(societyCode).child("visitorLogs");

        ref.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                visitorLogs.clear();
                for (DataSnapshot snap : snapshot.getChildren()) {
                    VisitorRequest visitor = snap.getValue(VisitorRequest.class);
                    visitorLogs.add(visitor);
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

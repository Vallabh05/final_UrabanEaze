package com.example.urbaneaze.models.Admin;

import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.urbaneaze.R;
import com.example.urbaneaze.models.Admin.AdminSecurityReportAdapter;
import com.example.urbaneaze.models.Watchman.SecurityReport;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AdminSecurityReportsActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private AdminSecurityReportAdapter adapter;
    private List<SecurityReport> reportList;

    private FirebaseAuth mAuth;
    private DatabaseReference usersRef, societyReportsRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_security_reports);

        recyclerView = findViewById(R.id.securityReportsRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        reportList = new ArrayList<>();
        adapter = new AdminSecurityReportAdapter(reportList);
        recyclerView.setAdapter(adapter);

        mAuth = FirebaseAuth.getInstance();
        String userId = mAuth.getCurrentUser() != null ? mAuth.getCurrentUser().getUid() : null;

        if (userId == null) {
            Toast.makeText(this, "User not authenticated", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        usersRef = FirebaseDatabase.getInstance().getReference("Users").child(userId);
        usersRef.get().addOnSuccessListener(snapshot -> {
            if (snapshot.exists()) {
                String role = snapshot.child("role").getValue(String.class);
                if (!"admin".equals(role)) {
                    Toast.makeText(this, "Access denied: Admins only", Toast.LENGTH_SHORT).show();
                    finish();
                    return;
                }

                String societyCode = snapshot.child("societyCode").getValue(String.class);
                if (societyCode != null) {
                    loadReports(societyCode);
                } else {
                    Toast.makeText(this, "Society code not found", Toast.LENGTH_SHORT).show();
                }
            }
        }).addOnFailureListener(e -> {
            Toast.makeText(this, "Failed to load user info", Toast.LENGTH_SHORT).show();
        });
    }

    private void loadReports(String societyCode) {
        societyReportsRef = FirebaseDatabase.getInstance()
                .getReference("societies")
                .child(societyCode)
                .child("security_reports");

        societyReportsRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                reportList.clear();
                for (DataSnapshot reportSnap : snapshot.getChildren()) {
                    SecurityReport report = reportSnap.getValue(SecurityReport.class);
                    if (report != null) {
                        reportList.add(report);
                    }
                }
                Collections.reverse(reportList); // Show latest first
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(AdminSecurityReportsActivity.this, "Failed to load reports", Toast.LENGTH_SHORT).show();
            }
        });
    }
}

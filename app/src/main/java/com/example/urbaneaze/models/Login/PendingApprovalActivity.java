package com.example.urbaneaze.models.Login;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.urbaneaze.R;
import com.example.urbaneaze.models.Admin.AdminDashboardActivity;
import com.example.urbaneaze.models.Members.MemberDashboardActivity;
import com.example.urbaneaze.models.Watchman.WatchmanDashboardActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class PendingApprovalActivity extends AppCompatActivity {
    private static final String TAG = "PendingApproval";
    private DatabaseReference requestRef;
    private String userId;
    private TextView approvalStatusText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pending_approval);

        approvalStatusText = findViewById(R.id.approvalStatusText);

        userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        if (userId == null) {
            Toast.makeText(this, "User ID not found. Please log in again.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        listenForApproval();
    }

    private void listenForApproval() {
        DatabaseReference userRoleRef = FirebaseDatabase.getInstance().getReference()
                .child("Users").child(userId).child("role");

        userRoleRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    String role = snapshot.getValue(String.class);
                    Log.d(TAG, "User role updated: " + role);

                    if (role != null) {
                        navigateToDashboardBasedOnRole(role);
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "Failed to listen for role updates", error.toException());
            }
        });
    }

    private void navigateToDashboardBasedOnRole(String role) {
        Class<?> dashboardClass = null;

        switch (role.toLowerCase()) {
            case "admin":
                dashboardClass = AdminDashboardActivity.class;
                break;
            case "member":
                dashboardClass = MemberDashboardActivity.class;
                break;
            case "watchman":
                dashboardClass = WatchmanDashboardActivity.class;
                break;
            default:
                Log.e(TAG, "Unknown role: " + role);
                return; // Don't navigate if role is unknown
        }

        Log.d(TAG, "Redirecting to: " + dashboardClass.getSimpleName());
        Intent intent = new Intent(PendingApprovalActivity.this, dashboardClass);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }



    

    private void navigateToDashboard(Class<?> dashboardClass) {
        Intent intent = new Intent(PendingApprovalActivity.this, dashboardClass);
        startActivity(intent);
        finish();
    }
}

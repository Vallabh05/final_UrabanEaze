package com.example.urbaneaze;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class MemberDashboardActivity extends AppCompatActivity {
    FirebaseAuth auth;
    TextView welcomeText;
    Button btnAnnouncements, btnBookFacility, btnMaintenance, btnPayments, btnProfile, btnLogout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_member_dashboard);

        auth = FirebaseAuth.getInstance();
        FirebaseUser user = auth.getCurrentUser();

        welcomeText = findViewById(R.id.welcomeText);
        btnAnnouncements = findViewById(R.id.btnAnnouncements);
        btnBookFacility = findViewById(R.id.btnBookFacility);
        btnMaintenance = findViewById(R.id.btnMaintenance);
        btnPayments = findViewById(R.id.btnPayments);
        btnProfile = findViewById(R.id.btnProfile);
        btnLogout = findViewById(R.id.btnLogout);

        // Display Welcome Message
        user.reload().addOnCompleteListener(task -> {
            FirebaseUser updatedUser = FirebaseAuth.getInstance().getCurrentUser();
            if (updatedUser != null && updatedUser.getDisplayName() != null) {
                welcomeText.setText("Welcome, " + updatedUser.getDisplayName());
            } else {
                welcomeText.setText("Welcome, User");
            }
        });


        // Button Click Listeners
        btnAnnouncements.setOnClickListener(v -> startActivity(new Intent(this, AnnouncementsActivity.class)));
        btnBookFacility.setOnClickListener(v -> startActivity(new Intent(this, FacilityBookingActivity.class)));
        btnMaintenance.setOnClickListener(v -> startActivity(new Intent(this, MaintenanceRequestsActivity.class)));
        btnPayments.setOnClickListener(v -> startActivity(new Intent(this, PaymentHistoryActivity.class)));
        btnProfile.setOnClickListener(v -> startActivity(new Intent(this, ProfileActivity.class)));

        // Logout Button
        btnLogout.setOnClickListener(v -> {
            auth.signOut();
            startActivity(new Intent(MemberDashboardActivity.this, LogRegInterface.class));
            finish();
        });
    }
}

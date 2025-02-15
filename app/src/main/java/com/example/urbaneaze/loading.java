package com.example.urbaneaze;

import android.content.Intent;
import android.os.Bundle;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.TextView;
import android.os.Handler;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;

public class loading extends AppCompatActivity {
    FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_loading);

        // Find the TextView
        TextView textView = findViewById(R.id.textView2);

        // Load fade-in animation
        Animation fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in);
        textView.startAnimation(fadeIn);

        // Initialize FirebaseAuth
        auth = FirebaseAuth.getInstance();

        // Determine the next activity
        Intent intent;

        if (auth.getCurrentUser() != null) {
            // User exists, go to Homepage
            intent = new Intent(loading.this, DashboardSelectionActivity.class);
        } else {
            // No user, redirect to login/signup screen
            intent = new Intent(loading.this, logresinterface.class);
        }


        // Delay and navigate to the appropriate screen
        new Handler().postDelayed(() -> {
            startActivity(intent);
            finish(); // Close the loading screen
        }, 3000); // 3 seconds delay
    }
}

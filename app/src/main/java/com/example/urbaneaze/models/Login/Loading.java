package com.example.urbaneaze.models.Login;

import android.content.Intent;
import android.os.Bundle;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.TextView;
import android.os.Handler;

import androidx.appcompat.app.AppCompatActivity;

import com.example.urbaneaze.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class Loading extends AppCompatActivity {
    FirebaseAuth auth;
    FirebaseAuth.AuthStateListener authStateListener;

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

        // AuthStateListener to check authentication state
        authStateListener = firebaseAuth -> {
            FirebaseUser user = firebaseAuth.getCurrentUser();
            Intent intent;

            if (user != null) {
                // User is logged in
                intent = new Intent(Loading.this, DashboardSelectionActivity.class);
            } else {
                // User is not logged in
                intent = new Intent(Loading.this, LogRegInterface.class);
            }

            // Delay navigation
            new Handler().postDelayed(() -> {
                startActivity(intent);
                finish();
            }, 3000);
        };
    }

    @Override
    protected void onStart() {
        super.onStart();
        auth.addAuthStateListener(authStateListener);
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (authStateListener != null) {
            auth.removeAuthStateListener(authStateListener);
        }
    }
}

package com.example.urbaneaze.models.Common;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import android.widget.TextView;

import com.example.urbaneaze.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class ProfileActivity extends AppCompatActivity {
    FirebaseAuth auth;
    TextView textViewProfile;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        auth = FirebaseAuth.getInstance();
        FirebaseUser user = auth.getCurrentUser();

        textViewProfile = findViewById(R.id.textViewProfile);

        if (user != null) {
            textViewProfile.setText("Name: " + user.getDisplayName() + "\nEmail: " + user.getEmail());
        } else {
            textViewProfile.setText("No user data available.");
        }
    }
}

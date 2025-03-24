package com.example.urbaneaze;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import android.widget.TextView;

public class AnnouncementsActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_announcements);

        TextView textView = findViewById(R.id.textViewAnnouncements);
        textView.setText("No new announcements at the moment.");
    }
}

package com.example.urbaneaze;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import android.widget.Button;
import android.widget.Toast;

public class FacilityBookingActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_facility_booking);

        Button btnBook = findViewById(R.id.btnBookFacility);
        btnBook.setOnClickListener(v -> Toast.makeText(this, "Facility booked successfully!", Toast.LENGTH_SHORT).show());
    }
}

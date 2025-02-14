package com.example.urbaneaze;


import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    private Button existingSocietyButton, newSocietyButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        existingSocietyButton = findViewById(R.id.existingSocietyButton);
        newSocietyButton = findViewById(R.id.newSocietyButton);

        newSocietyButton.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, SocietyRegistrationActivity.class);
            startActivity(intent);
        });

        existingSocietyButton.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, LoginActivity.class);
            startActivity(intent);
        });

    }
}

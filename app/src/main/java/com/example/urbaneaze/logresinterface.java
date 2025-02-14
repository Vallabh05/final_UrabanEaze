package com.example.urbaneaze;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class logresinterface extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_logresinterface);

        Button btnLogin = findViewById(R.id.btnLogin);
        Button btnRegister = findViewById(R.id.btnRegister);

        // Redirect to LoginActivity
        btnLogin.setOnClickListener(view -> {
            startActivity(new Intent(logresinterface.this, LoginActivity.class));
        });

        // Redirect to RegisterActivity
        btnRegister.setOnClickListener(view -> {
            startActivity(new Intent(logresinterface.this, RegisterActivity.class));
        });
    }
}

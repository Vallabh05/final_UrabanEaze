package com.example.urbaneaze;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class LogRegInterface extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_logresinterface);

        Button btnLogin = findViewById(R.id.btnLogin);
        Button btnRegister = findViewById(R.id.btnRegister);
        Button adminLoginButton = findViewById(R.id.adminLoginButton);

        // Redirect to LoginActivity
        btnLogin.setOnClickListener(view -> {
            startActivity(new Intent(LogRegInterface.this, LoginActivity.class));
        });

        adminLoginButton.setOnClickListener(v ->
                startActivity(new Intent(LogRegInterface.this, AdminLoginActivity.class))
        );

        // Redirect to RegisterActivity
        btnRegister.setOnClickListener(view -> {
            startActivity(new Intent(LogRegInterface.this, RegisterActivity.class));
        });
    }
}

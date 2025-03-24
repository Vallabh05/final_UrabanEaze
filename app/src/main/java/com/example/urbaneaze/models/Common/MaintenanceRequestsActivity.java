package com.example.urbaneaze.models.Common;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.urbaneaze.R;

public class MaintenanceRequestsActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_maintenance_requests);

        EditText issueInput = findViewById(R.id.editTextIssue);
        Button btnSubmit = findViewById(R.id.btnSubmitRequest);

        btnSubmit.setOnClickListener(v -> {
            String issue = issueInput.getText().toString();
            if (!issue.isEmpty()) {
                Toast.makeText(this, "Request submitted!", Toast.LENGTH_SHORT).show();
                issueInput.setText("");
            } else {
                Toast.makeText(this, "Please describe the issue.", Toast.LENGTH_SHORT).show();
            }
        });
    }
}

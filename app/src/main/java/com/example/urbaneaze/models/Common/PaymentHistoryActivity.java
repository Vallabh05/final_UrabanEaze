package com.example.urbaneaze.models.Common;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import android.widget.TextView;

import com.example.urbaneaze.R;

public class PaymentHistoryActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment_history);

        TextView textView = findViewById(R.id.textViewPayments);
        textView.setText("No payments found.");
    }
}

package com.example.urbaneaze.models.Common;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

import com.example.urbaneaze.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.*;

import java.text.SimpleDateFormat;
import java.util.*;

public class FakePaymentActivity extends AppCompatActivity {

    private Spinner paymentTypeSpinner;
    private EditText paymentAmountInput, paymentNoteInput;
    private Button btnMakePayment;
    private String societyCode;
    private FirebaseAuth mAuth;
    private FirebaseUser currentUser;
    private DatabaseReference paymentsRef;
    private DatabaseReference userSocietyRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_fake_payment);

        paymentTypeSpinner = findViewById(R.id.paymentTypeSpinner);
        paymentAmountInput = findViewById(R.id.paymentAmountInput);
        paymentNoteInput = findViewById(R.id.paymentNoteInput);
        btnMakePayment = findViewById(R.id.btnMakePayment);

        mAuth = FirebaseAuth.getInstance();
        currentUser = mAuth.getCurrentUser();

        // Fetch society code from shared preferences
        SharedPreferences sharedPreferences = getSharedPreferences("UserSession", Context.MODE_PRIVATE);
        societyCode = sharedPreferences.getString("societyCode", "");

        paymentsRef = FirebaseDatabase.getInstance().getReference("societies").child(societyCode).child("payments");

        // Assuming the user's society ID is stored in their user data
        userSocietyRef = FirebaseDatabase.getInstance().getReference("Users").child(currentUser.getUid()).child("societyCode");

        setupPaymentTypes();

        btnMakePayment.setOnClickListener(v -> makePayment());
    }

    private void setupPaymentTypes() {
        List<String> types = Arrays.asList("Maintenance", "Other");
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, types);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        paymentTypeSpinner.setAdapter(adapter);
    }

    private void makePayment() {
        String type = paymentTypeSpinner.getSelectedItem().toString();
        String amount = paymentAmountInput.getText().toString().trim();
        String note = paymentNoteInput.getText().toString().trim();

        if (TextUtils.isEmpty(amount)) {
            Toast.makeText(this, "Enter a valid amount", Toast.LENGTH_SHORT).show();
            return;
        }

        if (currentUser == null) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
            return;
        }

        String userId = currentUser.getUid();
        String paymentId = paymentsRef.child(userId).push().getKey();
        String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(new Date());

        // Get the society ID from the user
        userSocietyRef.get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                String societyId = task.getResult().getValue(String.class);
                if (societyId != null) {
                    Map<String, Object> paymentData = new HashMap<>();
                    paymentData.put("type", type);
                    paymentData.put("amount", amount);
                    paymentData.put("note", note);
                    paymentData.put("timestamp", timestamp);

                    // Save the payment under the society ID
                    if (paymentId != null) {
                        paymentsRef.child(paymentId).setValue(paymentData)
                                .addOnSuccessListener(unused -> {
                                    Toast.makeText(this, "Payment recorded successfully", Toast.LENGTH_SHORT).show();
                                    finish(); // go back to dashboard
                                });
                    }
                } else {
                    Toast.makeText(this, "User's society not found", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "Failed to fetch society info", Toast.LENGTH_SHORT).show();
            }
        });
    }
}

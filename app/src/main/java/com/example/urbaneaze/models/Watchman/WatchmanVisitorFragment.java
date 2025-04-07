// 📄 File: WatchmanVisitorFragment.java
package com.example.urbaneaze.models.Watchman;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.example.urbaneaze.R;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class WatchmanVisitorFragment extends Fragment {

    private EditText visitorNameInput, flatNumberInput;
    private Button btnSubmit;
    private DatabaseReference visitorRef;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_watchman_visitor, container, false);

        visitorNameInput = view.findViewById(R.id.visitorNameInput);
        flatNumberInput = view.findViewById(R.id.flatNumberInput);
        btnSubmit = view.findViewById(R.id.btnSubmitVisitor);

        visitorRef = FirebaseDatabase.getInstance().getReference("visitor_entries");

        btnSubmit.setOnClickListener(v -> submitVisitorEntry());

        return view;
    }

    private void submitVisitorEntry() {
        String name = visitorNameInput.getText().toString().trim();
        String flat = flatNumberInput.getText().toString().trim();

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(flat)) {
            Toast.makeText(getContext(), "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        String id = visitorRef.push().getKey();
        String timestamp = new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date());

        Map<String, Object> visitorData = new HashMap<>();
        visitorData.put("visitorName", name);
        visitorData.put("flatNumber", flat);
        visitorData.put("timestamp", timestamp);
        visitorData.put("status", "pending");

        if (id != null) {
            visitorRef.child(id).setValue(visitorData).addOnSuccessListener(unused -> {
                Toast.makeText(getContext(), "Visitor added successfully", Toast.LENGTH_SHORT).show();
                visitorNameInput.setText("");
                flatNumberInput.setText("");
            });
        }
    }
}

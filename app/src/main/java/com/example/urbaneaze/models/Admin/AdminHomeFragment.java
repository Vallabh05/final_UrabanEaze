package com.example.urbaneaze.models.Admin;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.urbaneaze.R;
import com.example.urbaneaze.models.Common.ComplainActivity;
import com.example.urbaneaze.models.Common.FacilityBookingActivity;
import com.example.urbaneaze.models.Common.FakePaymentActivity;
import com.example.urbaneaze.models.Common.FlatCarLogsActivity;
import com.example.urbaneaze.models.Common.PaymentHistoryActivity;
import com.example.urbaneaze.models.Common.VendorListActivity;
import com.example.urbaneaze.models.Common.ViewFacilityBookingsActivity;
import com.example.urbaneaze.models.Common.VisitorRequestsFragment;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class AdminHomeFragment extends Fragment {

    private DatabaseReference databaseRef;
    private TextView societyName, societyCodeText;
    private String adminSocietyCode;
    private ImageButton btnBook, btnViewFacilities, btnShowCarLogs, btnAddVendor;
    private FirebaseAuth mAuth;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_admin_home, container, false);

        societyName = view.findViewById(R.id.societyNameText);
        societyCodeText = view.findViewById(R.id.societyCodeText);
        btnBook = view.findViewById(R.id.btnAdminBook);
        btnViewFacilities = view.findViewById(R.id.btnViewFacilities);
        btnShowCarLogs = view.findViewById(R.id.btnShowCarLogs);
        btnAddVendor = view.findViewById(R.id.btnAddVendor);

        mAuth = FirebaseAuth.getInstance();
        databaseRef = FirebaseDatabase.getInstance().getReference();

        fetchAdminSocietyCode(); // ✅ Stores all needed SharedPreferences here

        ImageButton viewComplaintsButton = view.findViewById(R.id.viewComplaintsButton);
        ImageButton btnVendors = view.findViewById(R.id.btnVendors);
        ImageButton managePaymentsButton = view.findViewById(R.id.managePaymentsButton);
        ImageButton btnAdminPaymentHistory = view.findViewById(R.id.btnAdminPaymentHistory);
        ImageButton btnViewSecurityReports = view.findViewById(R.id.btnViewSecurityReports);

        btnViewSecurityReports.setOnClickListener(v -> startActivity(new Intent(getActivity(), AdminSecurityReportsActivity.class)));

        requireActivity().getSupportFragmentManager().beginTransaction()
                .replace(R.id.visitorRequestContainer, new VisitorRequestsFragment())
                .commit();

        // ✅ Cleaned-up complaint button logic (no Firebase call here)
        viewComplaintsButton.setOnClickListener(v -> {
            startActivity(new Intent(getActivity(), ComplainActivity.class));
        });

        btnShowCarLogs.setOnClickListener(v -> startActivity(new Intent(getActivity(), FlatCarLogsActivity.class)));

        btnAddVendor.setOnClickListener(v -> startActivity(new Intent(getActivity(), AddVendorActivity.class)));

        managePaymentsButton.setOnClickListener(v -> startActivity(new Intent(getActivity(), FakePaymentActivity.class)));

        btnAdminPaymentHistory.setOnClickListener(v -> startActivity(new Intent(getActivity(), PaymentHistoryActivity.class)));

        btnVendors.setOnClickListener(v -> startActivity(new Intent(getActivity(), VendorListActivity.class)));

        btnBook.setOnClickListener(v -> startActivity(new Intent(getActivity(), FacilityBookingActivity.class)));

        btnViewFacilities.setOnClickListener(v -> startActivity(new Intent(getActivity(), ViewFacilityBookingsActivity.class)));

        return view;
    }

    private void fetchAdminSocietyCode() {
        String uid = mAuth.getCurrentUser().getUid();

        databaseRef.child("Users").child(uid)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (snapshot.exists() && snapshot.child("societyCode").exists()) {
                            adminSocietyCode = snapshot.child("societyCode").getValue(String.class);
                            fetchSocietyName(adminSocietyCode);
                            societyCodeText.setText("Society code : " + adminSocietyCode);

                            // ✅ Save data to SharedPreferences
                            String name = snapshot.child("name").getValue(String.class);
                            String flatNumber = snapshot.child("flatNumber").getValue(String.class);

                            SharedPreferences prefs = requireActivity().getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
                            SharedPreferences.Editor editor = prefs.edit();
                            editor.putString("name", name != null ? name : "Unknown");
                            editor.putString("flatNumber", flatNumber != null ? flatNumber : "Unknown");
                            editor.putString("societyCode", adminSocietyCode);
                            editor.apply();

                        } else {
                            Toast.makeText(getContext(), "Society code not found for admin", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Toast.makeText(getContext(), "Error loading admin data", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void fetchSocietyName(String societyCode) {
        databaseRef.child("societies").child(societyCode).child("societyName")
                .get()
                .addOnSuccessListener(snapshot -> {
                    if (snapshot.exists()) {
                        societyName.setText(snapshot.getValue(String.class));
                    } else {
                        societyName.setText("Society Name Not Found");
                    }
                })
                .addOnFailureListener(error -> Toast.makeText(getContext(), "Error fetching society name", Toast.LENGTH_SHORT).show());
    }
}

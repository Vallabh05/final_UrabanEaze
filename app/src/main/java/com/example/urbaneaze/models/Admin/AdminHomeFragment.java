    package com.example.urbaneaze.models.Admin;

    import android.annotation.SuppressLint;
    import android.content.Intent;
    import android.os.Bundle;
    import android.util.Log;
    import android.view.LayoutInflater;
    import android.view.View;
    import android.view.ViewGroup;
    import android.widget.Button;
    import android.widget.ImageButton;
    import android.widget.TextView;
    import android.widget.Toast;

    import androidx.annotation.NonNull;
    import androidx.annotation.Nullable;
    import androidx.fragment.app.Fragment;
    import androidx.recyclerview.widget.LinearLayoutManager;
    import androidx.recyclerview.widget.RecyclerView;

    import com.example.urbaneaze.R;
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

    import java.util.ArrayList;
    import java.util.HashMap;
    import java.util.List;
    import java.util.Map;

    public class AdminHomeFragment extends Fragment {
        private DatabaseReference databaseRef;
        private TextView societyName,societyCodeText;
        private String adminSocietyCode;
        private ImageButton btnBook,btnViewFacilities,btnShowCarLogs,btnAddVendor;
        private FirebaseAuth mAuth;

        @Nullable
        @Override
        public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
            View view = inflater.inflate(R.layout.fragment_admin_home, container, false);


            societyName = view.findViewById(R.id.societyNameText);
            societyCodeText = view.findViewById(R.id.societyCodeText);
            btnBook = view.findViewById(R.id.btnAdminBook);
            btnViewFacilities=view.findViewById(R.id.btnViewFacilities);
            btnShowCarLogs=view.findViewById(R.id.btnShowCarLogs);
            btnAddVendor = view.findViewById(R.id.btnAddVendor);
            // Initialize Firebase
            mAuth = FirebaseAuth.getInstance();
            databaseRef = FirebaseDatabase.getInstance().getReference();

            fetchAdminSocietyCode();




            ImageButton viewComplaintsButton = view.findViewById(R.id.viewComplaintsButton);
            ImageButton btnVendors = view.findViewById(R.id.btnVendors);
            ImageButton managePaymentsButton = view.findViewById(R.id.managePaymentsButton);
            ImageButton btnAdminPaymentHistory = view.findViewById(R.id.btnAdminPaymentHistory);
            ImageButton btnViewSecurityReports = view.findViewById(R.id.btnViewSecurityReports);

            btnViewSecurityReports.setOnClickListener(v -> {
                Intent intent = new Intent(getActivity(), AdminSecurityReportsActivity.class);
                startActivity(intent);
            });

            requireActivity().getSupportFragmentManager().beginTransaction()
                    .replace(R.id.visitorRequestContainer, new VisitorRequestsFragment())
                    .commit();


            viewComplaintsButton.setOnClickListener(v -> {
                Intent intent = new Intent(getActivity(), ViewComplaintsActivity.class); // You need to create this activity
                startActivity(intent);
            });

            btnShowCarLogs.setOnClickListener(v -> {
                Intent intent = new Intent(getActivity(), FlatCarLogsActivity.class); // You need to create this activity
                startActivity(intent);
            });

            btnAddVendor.setOnClickListener(v -> {
                Intent intent = new Intent(getActivity(), AddVendorActivity.class); // You need to create this activity
                startActivity(intent);
            });


            managePaymentsButton.setOnClickListener(v -> {
                Intent intent = new Intent(getActivity(), FakePaymentActivity.class); // You need to create this activity
                startActivity(intent);
            });

            btnAdminPaymentHistory.setOnClickListener(v -> {
                Intent intent = new Intent(getActivity(), PaymentHistoryActivity.class); // You need to create this activity
                startActivity(intent);
            });

            btnVendors.setOnClickListener(v -> {
                Intent intent = new Intent(getActivity(), VendorListActivity.class); // You need to create this activity
                startActivity(intent);
            });


            btnBook.setOnClickListener(view1 -> {
                Intent intent = new Intent(getActivity(), FacilityBookingActivity.class);
                startActivity(intent);
            });

            btnViewFacilities.setOnClickListener(view1 -> {
                Intent intent = new Intent(getActivity(), ViewFacilityBookingsActivity.class);
                startActivity(intent);
            });

            return view;
        }


        private void fetchAdminSocietyCode() {
            databaseRef.child("Users").child(mAuth.getCurrentUser().getUid())
                    .addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot snapshot) {
                            if (snapshot.exists() && snapshot.child("societyCode").exists()) {
                                adminSocietyCode = snapshot.child("societyCode").getValue(String.class);
                                fetchSocietyName(adminSocietyCode);
                                societyCodeText.setText("Society code : "+ adminSocietyCode);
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
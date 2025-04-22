package com.example.urbaneaze.models.Members;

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
import com.example.urbaneaze.models.Common.AnnouncementFragment;
import com.example.urbaneaze.models.Common.ComplainActivity;
import com.example.urbaneaze.models.Common.FacilityBookingActivity;
import com.example.urbaneaze.models.Common.FakePaymentActivity;
import com.example.urbaneaze.models.Common.FlatCarLogsActivity;
import com.example.urbaneaze.models.Common.PaymentHistoryActivity;
import com.example.urbaneaze.models.Common.ProfileActivity;
import com.example.urbaneaze.models.Common.UserBookingsActivity;
import com.example.urbaneaze.models.Common.VendorListActivity;
import com.example.urbaneaze.models.Common.VisitorLogsActivity;
import com.example.urbaneaze.models.Common.VisitorPopupService;
import com.example.urbaneaze.models.Common.VisitorRequestsFragment;
import com.example.urbaneaze.models.Login.LogRegInterface;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class MemberHomeFragment extends Fragment {

    FirebaseAuth auth;
    TextView welcomeText, societyCodeText;
    ImageButton bookings, btnBookFacility, btnPayments, btnProfile, btnLogout, btnViewVisitorLogs, btnShowCarLogs, btnVendors;
    ImageButton btnPaymentHistory, btnComplain; // ✅ Added btnComplain
    private String societyCode;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_member_home, container, false);

        auth = FirebaseAuth.getInstance();
        FirebaseUser user = auth.getCurrentUser();

        // ✅ Start popup listener
        requireContext().startService(new Intent(requireContext(), VisitorPopupService.class));

        // Fetch society code from shared preferences
        SharedPreferences sharedPreferences = requireActivity().getSharedPreferences("UserSession", Context.MODE_PRIVATE);
        societyCode = sharedPreferences.getString("societyCode", "");

        welcomeText = view.findViewById(R.id.welcomeText);
        societyCodeText = view.findViewById(R.id.societyCodeText);
        bookings = view.findViewById(R.id.bookings);
        btnBookFacility = view.findViewById(R.id.btnBookFacility);
        btnPayments = view.findViewById(R.id.btnPayments);
        btnProfile = view.findViewById(R.id.btnProfile);
        btnLogout = view.findViewById(R.id.btnLogout);
        btnShowCarLogs = view.findViewById(R.id.btnShowCarLogs);
        btnPaymentHistory = view.findViewById(R.id.btnPaymentHistory);
        btnViewVisitorLogs = view.findViewById(R.id.btnViewVisitorLogs);
        btnVendors = view.findViewById(R.id.btnVendors);
        btnComplain = view.findViewById(R.id.btnComplain); // ✅ Initialize the complain button

        if (user != null && user.getDisplayName() != null) {
            welcomeText.setText("Welcome, " + user.getDisplayName());
            societyCodeText.setText("Society code : " + societyCode);
        } else {
            welcomeText.setText("Welcome, User");
        }

        // 💡 Button actions
        btnShowCarLogs.setOnClickListener(v -> startActivity(new Intent(requireContext(), FlatCarLogsActivity.class)));
        bookings.setOnClickListener(v -> startActivity(new Intent(requireContext(), UserBookingsActivity.class)));
        btnBookFacility.setOnClickListener(v -> startActivity(new Intent(requireContext(), FacilityBookingActivity.class)));
        btnPayments.setOnClickListener(v -> startActivity(new Intent(requireContext(), FakePaymentActivity.class)));
        btnProfile.setOnClickListener(v -> startActivity(new Intent(requireContext(), ProfileActivity.class)));
        btnViewVisitorLogs.setOnClickListener(v -> startActivity(new Intent(requireContext(), VisitorLogsActivity.class)));
        btnPaymentHistory.setOnClickListener(v -> startActivity(new Intent(requireContext(), PaymentHistoryActivity.class)));

        requireActivity().getSupportFragmentManager().beginTransaction()
                .replace(R.id.announcementContainer, new AnnouncementFragment())
                .commit();

        requireActivity().getSupportFragmentManager().beginTransaction()
                .replace(R.id.visitorRequestContainer, new VisitorRequestsFragment())
                .commit();

        btnLogout.setOnClickListener(v -> {
            auth.signOut();
            startActivity(new Intent(requireContext(), LogRegInterface.class));
            requireActivity().finish();
        });

        btnViewVisitorLogs.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), FlatCarLogsActivity.class);
            startActivity(intent);
        });

        btnVendors.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), VendorListActivity.class);
            startActivity(intent);
        });

        // ✅ Complain button logic
        btnComplain.setOnClickListener(v -> {
            FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();

            if (currentUser != null) {
                String uid = currentUser.getUid();

                DatabaseReference userRef = FirebaseDatabase.getInstance()
                        .getReference("Users")
                        .child(uid);

                userRef.addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (snapshot.exists()) {
                            String name = snapshot.child("name").getValue(String.class);
                            String flatNumber = snapshot.child("flatNumber").getValue(String.class);
                            String societyCode = snapshot.child("societyCode").getValue(String.class);

                            // ✅ DEBUG: Check if flatNumber is missing
                            if (flatNumber == null) {
                                Toast.makeText(requireContext(), "⚠ Flat number is null! Check Firebase path or value.", Toast.LENGTH_LONG).show();
                            }

                            SharedPreferences prefs = requireActivity().getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
                            SharedPreferences.Editor editor = prefs.edit();
                            editor.putString("name", name != null ? name : "Unknown");
                            editor.putString("flatNumber", flatNumber != null ? flatNumber : "Unknown");
                            editor.putString("societyCode", societyCode != null ? societyCode : "Unknown");
                            editor.apply();

                            startActivity(new Intent(requireContext(), ComplainActivity.class));
                        } else {
                            Toast.makeText(requireContext(), "User data not found in Firebase", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Toast.makeText(requireContext(), "Failed to fetch user data", Toast.LENGTH_SHORT).show();
                    }
                });
            } else {
                Toast.makeText(requireContext(), "User not logged in", Toast.LENGTH_SHORT).show();
            }
        });


        return view;
    }
}

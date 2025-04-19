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

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.urbaneaze.R;
import com.example.urbaneaze.models.Common.AnnouncementFragment;
import com.example.urbaneaze.models.Common.AnnouncementsActivity;
import com.example.urbaneaze.models.Common.FacilityBookingActivity;
import com.example.urbaneaze.models.Common.FakePaymentActivity;
import com.example.urbaneaze.models.Common.FlatCarLogsActivity;
import com.example.urbaneaze.models.Common.PaymentHistoryActivity;
import com.example.urbaneaze.models.Common.ProfileActivity;
import com.example.urbaneaze.models.Common.UserBookingsActivity;
import com.example.urbaneaze.models.Common.VendorListActivity;
import com.example.urbaneaze.models.Common.ViewFacilityBookingsActivity;
import com.example.urbaneaze.models.Common.VisitorLogsActivity;
import com.example.urbaneaze.models.Common.VisitorPopupService;
import com.example.urbaneaze.models.Common.VisitorRequestsFragment;
import com.example.urbaneaze.models.Login.LogRegInterface;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class MemberHomeFragment extends Fragment {

    FirebaseAuth auth;
    TextView welcomeText,societyCodeText;
    ImageButton bookings, btnBookFacility, btnPayments, btnProfile, btnLogout,btnViewVisitorLogs, btnShowCarLogs,btnVendors;
    ImageButton btnPaymentHistory;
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
        SharedPreferences sharedPreferences = requireActivity().getSharedPreferences("UserSession", getContext().MODE_PRIVATE);
        societyCode = sharedPreferences.getString("societyCode", "");

        welcomeText = view.findViewById(R.id.welcomeText);
        societyCodeText = view.findViewById(R.id.societyCodeText);
        bookings = view.findViewById(R.id.bookings);
        btnBookFacility = view.findViewById(R.id.btnBookFacility);
        btnPayments = view.findViewById(R.id.btnPayments); // 🆕
        btnProfile = view.findViewById(R.id.btnProfile);
        btnLogout = view.findViewById(R.id.btnLogout);
        btnShowCarLogs = view.findViewById(R.id.btnShowCarLogs);
        btnPaymentHistory=view.findViewById(R.id.btnPaymentHistory);
        btnViewVisitorLogs = view.findViewById(R.id.btnViewVisitorLogs);
        btnVendors=view.findViewById(R.id.btnVendors);


        if (user != null && user.getDisplayName() != null) {
            welcomeText.setText("Welcome, " + user.getDisplayName());
            societyCodeText.setText("Society code : "+societyCode);
        } else {
            welcomeText.setText("Welcome, User");
        }


        // 💡 Button actions
        btnShowCarLogs.setOnClickListener(v -> startActivity(new Intent(requireContext(), FlatCarLogsActivity.class)));
        bookings.setOnClickListener(v -> startActivity(new Intent(requireContext(), UserBookingsActivity.class)));
        btnBookFacility.setOnClickListener(v -> startActivity(new Intent(requireContext(), FacilityBookingActivity.class)));
        btnPayments.setOnClickListener(v -> startActivity(new Intent(requireContext(), FakePaymentActivity.class))); // 🆕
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
            Intent intent = new Intent(requireContext(), FlatCarLogsActivity.class); // You need to create this activity
            startActivity(intent);
        });

        btnVendors.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), VendorListActivity.class); // You need to create this activity
            startActivity(intent);
        });


        return view;
    }


}

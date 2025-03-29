package com.example.urbaneaze.models.Members;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.urbaneaze.models.Common.AnnouncementFragment;
import com.example.urbaneaze.models.Common.AnnouncementsActivity;
import com.example.urbaneaze.models.Common.FacilityBookingActivity;
import com.example.urbaneaze.models.Common.VisitorRequestsFragment;
import com.example.urbaneaze.models.Login.LogRegInterface;
import com.example.urbaneaze.models.Common.MaintenanceRequestsActivity;
import com.example.urbaneaze.models.Common.PaymentHistoryActivity;
import com.example.urbaneaze.models.Common.ProfileActivity;
import com.example.urbaneaze.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class MemberHomeFragment extends Fragment {

    FirebaseAuth auth;
    TextView welcomeText;
    ImageButton btnAnnouncements, btnBookFacility, btnMaintenance, btnPayments, btnProfile, btnLogout;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_member_home, container, false);

        // Initialize Firebase Auth
        auth = FirebaseAuth.getInstance();
        FirebaseUser user = auth.getCurrentUser();

        // Bind UI elements
        welcomeText = view.findViewById(R.id.welcomeText);
        btnAnnouncements = view.findViewById(R.id.btnAnnouncements);
        btnBookFacility = view.findViewById(R.id.btnBookFacility);
        btnMaintenance = view.findViewById(R.id.btnMaintenance);
        btnPayments = view.findViewById(R.id.btnPayments);
        btnProfile = view.findViewById(R.id.btnProfile);
        btnLogout = view.findViewById(R.id.btnLogout);

        // Display Welcome Message
        if (user != null && user.getDisplayName() != null) {
            welcomeText.setText("Welcome, " + user.getDisplayName());
        } else {
            welcomeText.setText("Welcome, User");
        }

        // Button Click Listeners
        btnAnnouncements.setOnClickListener(v -> startActivity(new Intent(requireContext(), AnnouncementsActivity.class)));
        btnBookFacility.setOnClickListener(v -> startActivity(new Intent(requireContext(), FacilityBookingActivity.class)));
        btnMaintenance.setOnClickListener(v -> startActivity(new Intent(requireContext(), MaintenanceRequestsActivity.class)));
        btnPayments.setOnClickListener(v -> startActivity(new Intent(requireContext(), PaymentHistoryActivity.class)));
        btnProfile.setOnClickListener(v -> startActivity(new Intent(requireContext(), ProfileActivity.class)));

        requireActivity().getSupportFragmentManager().beginTransaction()
                .replace(R.id.announcementContainer, new AnnouncementFragment())
                .commit();

        requireActivity().getSupportFragmentManager().beginTransaction()
                .replace(R.id.visitorRequestContainer, new VisitorRequestsFragment())
                .commit();



        // Logout Button
        btnLogout.setOnClickListener(v -> {
            auth.signOut();
            startActivity(new Intent(requireContext(), LogRegInterface.class));
            requireActivity().finish();
        });

        return view;
    }
}

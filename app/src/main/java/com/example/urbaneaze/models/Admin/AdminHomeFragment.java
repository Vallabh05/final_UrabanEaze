package com.example.urbaneaze.models.Admin;

import android.content.Intent;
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
import com.example.urbaneaze.models.Common.AnnouncementsActivity;
import com.example.urbaneaze.models.Common.FacilityBookingActivity;
import com.example.urbaneaze.models.Common.PaymentHistoryActivity;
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
    private FirebaseAuth mAuth;
    private TextView societyName;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_admin_home, container, false);

        // Initialize Firebase
        mAuth = FirebaseAuth.getInstance();
        databaseRef = FirebaseDatabase.getInstance().getReference();

        // Bind views
        societyName = view.findViewById(R.id.societyNameText);
        ImageButton approveMembersButton = view.findViewById(R.id.approveMembersButton);
        ImageButton viewComplaintsButton = view.findViewById(R.id.viewComplaintsButton);
        ImageButton bookFacilityButton = view.findViewById(R.id.btnAdminBook);
        ImageButton postAnnouncementButton = view.findViewById(R.id.postAnnouncementButton);
        ImageButton managePaymentsButton = view.findViewById(R.id.managePaymentsButton);
        ImageButton btnViewFacilities = view.findViewById(R.id.btnViewFacilities);
        ImageButton btnAdminPaymentHistory = view.findViewById(R.id.btnAdminPaymentHistory);

        // Load Admin Society Code and Fragments
        fetchAdminSocietyCode();

        requireActivity().getSupportFragmentManager().beginTransaction()
                .replace(R.id.announcementContainer, new AnnouncementFragment())
                .commit();

        requireActivity().getSupportFragmentManager().beginTransaction()
                .replace(R.id.visitorRequestContainer, new VisitorRequestsFragment())
                .commit();

        // Button Clicks


        viewComplaintsButton.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), ViewComplaintsActivity.class)));

        bookFacilityButton.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), FacilityBookingActivity.class)));

        postAnnouncementButton.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), AnnouncementsActivity.class)));

        managePaymentsButton.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), PaymentHistoryActivity.class)));

        btnAdminPaymentHistory.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), PaymentHistoryActivity.class)));

        btnViewFacilities.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), ViewFacilityBookingsActivity.class)));

        return view;
    }

    private void fetchAdminSocietyCode() {
        String userId = mAuth.getCurrentUser().getUid();
        databaseRef.child("Users").child(userId).child("societyCode")
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (snapshot.exists()) {
                            String societyCode = snapshot.getValue(String.class);
                            fetchSocietyName(societyCode);
                        } else {
                            Toast.makeText(getContext(), "Society code not found.", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Toast.makeText(getContext(), "Error fetching admin data", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void fetchSocietyName(String societyCode) {
        databaseRef.child("societies").child(societyCode).child("societyName")
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (snapshot.exists()) {
                            societyName.setText(snapshot.getValue(String.class));
                        } else {
                            societyName.setText("Society Name Not Found");
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        societyName.setText("Error");
                    }
                });
    }
}

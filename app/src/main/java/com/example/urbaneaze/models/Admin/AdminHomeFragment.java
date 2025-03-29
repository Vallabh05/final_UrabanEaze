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

import com.example.urbaneaze.models.Common.AnnouncementFragment;
import com.example.urbaneaze.models.Common.AnnouncementsActivity;
import com.example.urbaneaze.models.Common.FacilityBookingActivity;
import com.example.urbaneaze.models.Common.PaymentHistoryActivity;
import com.example.urbaneaze.R;
import com.example.urbaneaze.models.Common.VisitorRequestsFragment;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class AdminHomeFragment extends Fragment {
    private DatabaseReference databaseRef;
    private TextView societyName;
    private String adminSocietyCode;
    private FirebaseAuth mAuth;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_admin_home, container, false);

        // Initialize views
        societyName = view.findViewById(R.id.societyNameText);
        ImageButton approveMembersButton = view.findViewById(R.id.approveMembersButton);
        ImageButton viewComplaintsButton = view.findViewById(R.id.viewComplaintsButton);
        ImageButton bookFacilityButton = view.findViewById(R.id.btnAdminBook);
        ImageButton postAnnouncementButton = view.findViewById(R.id.postAnnouncementButton);
        ImageButton managePaymentsButton = view.findViewById(R.id.managePaymentsButton);

        // Initialize Firebase
        mAuth = FirebaseAuth.getInstance();
        databaseRef = FirebaseDatabase.getInstance().getReference();

        fetchAdminSocietyCode();

        requireActivity().getSupportFragmentManager().beginTransaction()
                .replace(R.id.announcementContainer, new AnnouncementFragment())
                .commit();

        requireActivity().getSupportFragmentManager().beginTransaction()
                .replace(R.id.visitorRequestContainer, new VisitorRequestsFragment())
                .commit();


        // Set button click listeners
        viewComplaintsButton.setOnClickListener(v -> startActivity(new Intent(getActivity(), ViewComplaintsActivity.class)));
        bookFacilityButton.setOnClickListener(v -> startActivity(new Intent(getActivity(), FacilityBookingActivity.class)));
        postAnnouncementButton.setOnClickListener(v -> startActivity(new Intent(getActivity(), AnnouncementsActivity.class)));
        managePaymentsButton.setOnClickListener(v -> startActivity(new Intent(getActivity(), PaymentHistoryActivity.class)));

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
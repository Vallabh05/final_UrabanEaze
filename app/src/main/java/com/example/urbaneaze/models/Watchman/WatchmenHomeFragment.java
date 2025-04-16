package com.example.urbaneaze.models.Watchman;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;

import com.example.urbaneaze.R;
import com.example.urbaneaze.models.Common.CarEntryActivity;
import com.example.urbaneaze.models.Common.CarEntryService;

public class WatchmenHomeFragment extends Fragment {

    private String societyCode;


    public WatchmenHomeFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_watchmen_home, container, false);

        Button btnFacilityBooking = view.findViewById(R.id.btnFacilityBooking);
        Button btnCarLogs = view.findViewById(R.id.btnCarLogs);


        // 🔹 Fetch societyCode and start service
        fetchSocietyCodeAndStartService();

        btnFacilityBooking.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), WatchmanFacilityBookingActivity.class);
            startActivity(intent);
        });

        btnCarLogs.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), CarEntryActivity.class);
            startActivity(intent);
        });

        return view;
    }

    private void fetchSocietyCodeAndStartService() {
        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        DatabaseReference userRef = FirebaseDatabase.getInstance().getReference("Users").child(userId);
        userRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                if (snapshot.exists() && "watchman".equals(snapshot.child("role").getValue(String.class))) {
                    societyCode = snapshot.child("societyCode").getValue(String.class);

                    // ✅ Correct context and service start
                    Intent serviceIntent = new Intent(requireContext(), CarEntryService.class);
                    serviceIntent.putExtra("societyCode", societyCode);
                    requireContext().startService(serviceIntent);
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                Toast.makeText(getContext(), "Failed to fetch societyCode", Toast.LENGTH_SHORT).show();
            }
        });
    }

}

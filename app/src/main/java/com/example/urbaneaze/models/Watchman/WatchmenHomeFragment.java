package com.example.urbaneaze.models.Watchman;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import androidx.fragment.app.Fragment;

import com.example.urbaneaze.R;

public class WatchmenHomeFragment extends Fragment {

    public WatchmenHomeFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_watchmen_home, container, false);

        // Initialize the Button
        Button btnFacilityBooking = view.findViewById(R.id.btnFacilityBooking);

        // Set OnClickListener for the button
        btnFacilityBooking.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), WatchmanFacilityBookingActivity.class);
            startActivity(intent);
        });

        return view;
    }
}

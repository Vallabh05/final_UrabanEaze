package com.example.urbaneaze.models.Watchman;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import com.example.urbaneaze.R;
import com.example.urbaneaze.models.Login.LoginActivity;
import com.google.firebase.auth.FirebaseAuth;

public class WatchmanProfileFragment extends Fragment {

    private FirebaseAuth mAuth;

    public WatchmanProfileFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_watchman_profile, container, false);

        mAuth = FirebaseAuth.getInstance();

        // Populate profile header
        SharedPreferences session = requireActivity().getSharedPreferences("UserSession", 0);
        String name = session.getString("name", "Watchman");
        TextView tvName = view.findViewById(R.id.tvProfileName);
        TextView tvInitial = view.findViewById(R.id.tvProfileInitial);
        tvName.setText(name);
        tvInitial.setText(name.isEmpty() ? "W" : String.valueOf(name.charAt(0)).toUpperCase());

        Button btnLogout = view.findViewById(R.id.btnLogout);

        // Set Click Listener for Logout Button
        btnLogout.setOnClickListener(v -> logoutUser());

        return view;
    }

    private void logoutUser() {
        // Sign out from Firebase
        mAuth.signOut();

        // Clear user session
        SharedPreferences sharedPreferences = requireActivity().getSharedPreferences("UserSession", getContext().MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.clear();
        editor.apply();

        // Show logout message
        Toast.makeText(getActivity(), "Logged out successfully", Toast.LENGTH_SHORT).show();

        // Redirect to Login Activity
        Intent intent = new Intent(getActivity(), LoginActivity.class);
        startActivity(intent);
        requireActivity().finish();
    }
}

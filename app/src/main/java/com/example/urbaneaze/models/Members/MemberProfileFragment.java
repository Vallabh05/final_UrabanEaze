package com.example.urbaneaze.models.Members;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.urbaneaze.R;
import com.example.urbaneaze.models.Login.LogRegInterface;
import com.google.firebase.auth.FirebaseAuth;

public class MemberProfileFragment extends Fragment {

    private FirebaseAuth auth;
    private ImageButton btnLogout;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        // Inflate the fragment layout and store it in a View object
        View view = inflater.inflate(R.layout.fragment_member_profile, container, false);

        // Initialize Firebase Auth
        auth = FirebaseAuth.getInstance();

        // Find the logout button and set up click listener
        btnLogout = view.findViewById(R.id.btnLogout);
        btnLogout.setOnClickListener(v -> {
            auth.signOut();
            startActivity(new Intent(requireContext(), LogRegInterface.class));
            requireActivity().finish();
        });

        return view;
    }
}

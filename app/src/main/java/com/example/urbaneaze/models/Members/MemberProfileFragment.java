package com.example.urbaneaze.models.Members;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.urbaneaze.R;
import com.example.urbaneaze.models.Login.LogRegInterface;
import com.google.firebase.auth.FirebaseAuth;

public class MemberProfileFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_member_profile, container, false);

        SharedPreferences session = requireActivity().getSharedPreferences("UserSession", 0);
        String name = session.getString("name", "Member");
        String flat = session.getString("flatNumber", "");

        TextView tvName = view.findViewById(R.id.tvProfileName);
        TextView tvFlat = view.findViewById(R.id.tvProfileFlat);
        TextView tvInitial = view.findViewById(R.id.tvProfileInitial);

        tvName.setText(name);
        tvFlat.setText(flat.isEmpty() ? "" : "Flat " + flat);
        tvInitial.setText(name.isEmpty() ? "?" : String.valueOf(name.charAt(0)).toUpperCase());

        Button btnLogout = view.findViewById(R.id.btnLogout);
        btnLogout.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            requireActivity().getSharedPreferences("UserSession", 0).edit().clear().apply();
            startActivity(new Intent(requireContext(), LogRegInterface.class));
            requireActivity().finish();
        });

        return view;
    }
}

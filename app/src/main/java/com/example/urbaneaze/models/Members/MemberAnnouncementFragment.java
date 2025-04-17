package com.example.urbaneaze.models.Members;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.urbaneaze.R;
import com.example.urbaneaze.models.Members.MemberAnnouncementAdapter;
import com.example.urbaneaze.models.Members.MemberAnnouncementModel;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;

public class MemberAnnouncementFragment extends Fragment {

    private RecyclerView recyclerView;
    private MemberAnnouncementAdapter adapter;
    private ArrayList<MemberAnnouncementModel> announcementList;
    private DatabaseReference databaseRef;
    private String societyCode;

    private static final String SOCIETIES_PATH = "societies";
    private static final String ANNOUNCEMENTS_PATH = "announcements";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_member_announcement, container, false);

        recyclerView = view.findViewById(R.id.announcementRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false));
        announcementList = new ArrayList<>();
        adapter = new MemberAnnouncementAdapter(announcementList, getContext());
        recyclerView.setAdapter(adapter);

        // Fetch society code from shared preferences
        SharedPreferences sharedPreferences = requireActivity().getSharedPreferences("UserSession", getContext().MODE_PRIVATE);
        societyCode = sharedPreferences.getString("societyCode", "");

        if (!TextUtils.isEmpty(societyCode)) {
            databaseRef = FirebaseDatabase.getInstance().getReference();
            fetchAllAnnouncements();
        } else {
            Toast.makeText(getContext(), "Error: Society code is missing!", Toast.LENGTH_SHORT).show();
        }

        return view;
    }

    private void fetchAllAnnouncements() {
        databaseRef.child(SOCIETIES_PATH).child(societyCode).child(ANNOUNCEMENTS_PATH)
                .orderByChild("timestamp")
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        announcementList.clear();

                        for (DataSnapshot dataSnapshot : snapshot.getChildren()) {
                            String text = dataSnapshot.child("text").getValue(String.class);
                            String fileUrl = dataSnapshot.child("fileUrl").getValue(String.class);
                            String timestamp = dataSnapshot.child("timestamp").getValue(String.class);

                            if (text != null && !text.trim().isEmpty()) {
                                if (fileUrl == null) fileUrl = "";
                                if (timestamp == null) timestamp = "Unknown time";

                                MemberAnnouncementModel model = new MemberAnnouncementModel(text, fileUrl, timestamp);
                                announcementList.add(0, model); // Add to top: latest first
                            }
                        }

                        adapter.notifyDataSetChanged();

                        if (announcementList.isEmpty()) {
                            Toast.makeText(getContext(), "No announcements available.", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Toast.makeText(getContext(), "Failed to fetch announcements: " + error.getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }

}

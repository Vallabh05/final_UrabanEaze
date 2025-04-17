package com.example.urbaneaze.models.Common;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.example.urbaneaze.R;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.Map;

public class AnnouncementFragment extends Fragment {

    private static final String TAG = "AnnouncementFragment";
    private TextView announcementTextView, noAnnouncementText, announcementTimestamp;
    private ImageView announcementFileImage;

    private DatabaseReference databaseRef;
    private String societyCode;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        databaseRef = FirebaseDatabase.getInstance().getReference();

        SharedPreferences sharedPreferences = requireActivity().getSharedPreferences("UserSession", getContext().MODE_PRIVATE);
        societyCode = sharedPreferences.getString("societyCode", "");

        if (societyCode == null || societyCode.isEmpty()) {
            Log.e(TAG, "Society code is missing.");
        }
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_announcement, container, false);

        announcementTextView = view.findViewById(R.id.announcementTextView);
        noAnnouncementText = view.findViewById(R.id.noAnnouncementText);
        announcementFileImage = view.findViewById(R.id.announcementFileImage);
        announcementTimestamp = view.findViewById(R.id.announcementTimestamp);

        fetchLatestAnnouncement();

        return view;
    }

    private void fetchLatestAnnouncement() {
        if (societyCode == null || societyCode.isEmpty()) {
            Toast.makeText(getContext(), "Error: Society code missing.", Toast.LENGTH_SHORT).show();
            return;
        }

        databaseRef.child("societies").child(societyCode).child("announcements")
                .orderByChild("timestamp").limitToLast(1)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (snapshot.exists()) {
                            for (DataSnapshot announcementSnapshot : snapshot.getChildren()) {
                                String text = announcementSnapshot.child("text").getValue(String.class);
                                String fileUrl = announcementSnapshot.child("fileUrl").getValue(String.class);
                                String timestamp = announcementSnapshot.child("timestamp").getValue(String.class); // 🔁

                                if (text != null) {
                                    announcementTextView.setText(text);
                                    announcementTextView.setVisibility(View.VISIBLE);
                                }

                                if (fileUrl != null && !fileUrl.isEmpty()) {
                                    announcementFileImage.setVisibility(View.VISIBLE);
                                    Glide.with(requireContext())
                                            .load(fileUrl)
                                            .placeholder(R.drawable.ic_file_placeholder)
                                            .into(announcementFileImage);
                                } else {
                                    announcementFileImage.setVisibility(View.GONE);
                                }

                                if (timestamp != null) {
                                    announcementTimestamp.setText("Posted on: " + timestamp);
                                    announcementTimestamp.setVisibility(View.VISIBLE);
                                } else {
                                    announcementTimestamp.setVisibility(View.GONE);
                                }

                                noAnnouncementText.setVisibility(View.GONE);
                            }
                        } else {
                            noAnnouncementText.setVisibility(View.VISIBLE);
                            announcementTextView.setVisibility(View.GONE);
                            announcementFileImage.setVisibility(View.GONE);
                            announcementTimestamp.setVisibility(View.GONE);
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Log.e(TAG, "Error fetching announcements", error.toException());
                        Toast.makeText(getContext(), "Failed to load announcements.", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}

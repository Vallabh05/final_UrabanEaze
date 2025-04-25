package com.example.urbaneaze.models.Admin;

import android.app.ProgressDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.urbaneaze.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.Executors;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class AdminAnnouncementFragment extends Fragment {

    private static final int PICK_FILE_REQUEST = 1;
    private static final String TAG = "AdminAnnouncement";

    private EditText announcementText;
    private Button uploadFileButton, postAnnouncementButton;
    private Uri fileUri;

    private RecyclerView announcementRecyclerView;
    private List<Map.Entry<String, Announcement>> announcementList = new ArrayList<>();
    private AnnouncementAdapter adapter;

    private FirebaseAuth mAuth;
    private DatabaseReference databaseRef;
    private String societyCode;

    public static final String SUPABASE_URL = "https://emioewngkmxbnylxsaob.supabase.co";
    public static final String SUPABASE_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImVtaW9ld25na214Ym55bHhzYW9iIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NDI4NDg5NDEsImV4cCI6MjA1ODQyNDk0MX0.qpOpdFxuc-RU0bmDnwGloEjlOTknjCVIaMZv_5lRB_Q";
    public static final String SUPABASE_BUCKET = "urbaneaze";

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mAuth = FirebaseAuth.getInstance();
        databaseRef = FirebaseDatabase.getInstance().getReference();

        SharedPreferences sharedPreferences = requireActivity().getSharedPreferences("UserSession", getContext().MODE_PRIVATE);
        societyCode = sharedPreferences.getString("societyCode", "");

        if (societyCode == null || societyCode.isEmpty()) {
            fetchSocietyCodeFromFirebase();
        }
    }

    private void fetchSocietyCodeFromFirebase() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) return;

        databaseRef.child("societies").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                for (DataSnapshot societySnapshot : snapshot.getChildren()) {
                    String societyCodeTemp = societySnapshot.getKey();
                    String adminId = societySnapshot.child("adminId").getValue(String.class);

                    if (adminId != null && adminId.equals(currentUser.getUid())) {
                        societyCode = societyCodeTemp;
                        SharedPreferences sharedPreferences = requireActivity().getSharedPreferences("UserSession", getContext().MODE_PRIVATE);
                        sharedPreferences.edit().putString("societyCode", societyCode).apply();
                        return;
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "Error fetching society code", error.toException());
            }
        });
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_admin_announcements, container, false);

        announcementText = view.findViewById(R.id.announcementText);
        uploadFileButton = view.findViewById(R.id.uploadFileButton);
        postAnnouncementButton = view.findViewById(R.id.postAnnouncementButton);
        announcementRecyclerView = view.findViewById(R.id.announcementRecyclerView);

        announcementRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new AnnouncementAdapter();
        announcementRecyclerView.setAdapter(adapter);

        uploadFileButton.setOnClickListener(v -> selectFile());
        postAnnouncementButton.setOnClickListener(v -> postAnnouncement());

        loadAnnouncements();

        return view;
    }

    private void selectFile() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("*/*");
        startActivityForResult(intent, PICK_FILE_REQUEST);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_FILE_REQUEST && resultCode == getActivity().RESULT_OK && data != null) {
            fileUri = data.getData();
            Toast.makeText(getContext(), "File selected: " + getFileName(fileUri), Toast.LENGTH_SHORT).show();
        }
    }

    private void postAnnouncement() {
        String text = announcementText.getText().toString().trim();
        if (text.isEmpty()) {
            Toast.makeText(getContext(), "Please enter announcement text", Toast.LENGTH_SHORT).show();
            return;
        }

        if (fileUri != null) {
            uploadFileToSupabase(text);
        } else {
            saveAnnouncementToFirebase(text, null);
        }
    }

    private void uploadFileToSupabase(String text) {
        ProgressDialog progressDialog = new ProgressDialog(getContext());
        progressDialog.setMessage("Uploading file...");
        progressDialog.show();

        String originalName = getFileName(fileUri);
        String extension = originalName.contains(".") ? originalName.substring(originalName.lastIndexOf(".")) : "";
        String fileName = UUID.randomUUID().toString() + extension;
        String filePath = "Announcements/" + societyCode + "/" + fileName;

        // ✅ CORRECT SUPABASE UPLOAD URL
        String uploadUrl = SUPABASE_URL + "/storage/v1/object/" + SUPABASE_BUCKET + "/" + filePath;

        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                InputStream inputStream = requireActivity().getContentResolver().openInputStream(fileUri);
                byte[] fileBytes = new byte[inputStream.available()];
                inputStream.read(fileBytes);
                inputStream.close();

                OkHttpClient client = new OkHttpClient();
                RequestBody requestBody = RequestBody.create(fileBytes, MediaType.parse("application/octet-stream"));
                Request request = new Request.Builder()
                        .url(uploadUrl)
                        .addHeader("Authorization", "Bearer " + SUPABASE_KEY)
                        .addHeader("x-upsert", "true")
                        .addHeader("Content-Type", "application/octet-stream")
                        .put(requestBody)
                        .build();

                Response response = client.newCall(request).execute();

                if (response.isSuccessful()) {
                    String fileUrl = SUPABASE_URL + "/storage/v1/object/public/" + SUPABASE_BUCKET + "/" + filePath;
                    Log.d(TAG, "File uploaded: " + fileUrl);
                    requireActivity().runOnUiThread(() -> {
                        saveAnnouncementToFirebase(text, fileUrl);
                        progressDialog.dismiss();
                    });
                } else {
                    String error = response.body() != null ? response.body().string() : "No response body";
                    Log.e(TAG, "Upload failed: " + error);
                    requireActivity().runOnUiThread(() -> {
                        Toast.makeText(getContext(), "Upload failed: " + error, Toast.LENGTH_LONG).show();
                        progressDialog.dismiss();
                    });
                }

            } catch (Exception e) {
                Log.e(TAG, "Upload error", e);
                requireActivity().runOnUiThread(() -> {
                    Toast.makeText(getContext(), "Upload failed", Toast.LENGTH_SHORT).show();
                    progressDialog.dismiss();
                });
            }
        });
    }

    private String getFileName(Uri uri) {
        Cursor cursor = requireActivity().getContentResolver().query(uri, null, null, null, null);
        if (cursor != null) {
            int nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
            cursor.moveToFirst();
            String name = cursor.getString(nameIndex);
            cursor.close();
            return name;
        }
        return "file";
    }

    private void saveAnnouncementToFirebase(String text, String fileUrl) {
        String announcementId = databaseRef.child("societies").child(societyCode).child("announcements").push().getKey();
        if (announcementId == null) return;

        String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());
        Announcement announcement = new Announcement(text, fileUrl, timestamp);

        databaseRef.child("societies").child(societyCode).child("announcements").child(announcementId)
                .setValue(announcement)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(getContext(), "Announcement posted!", Toast.LENGTH_SHORT).show();
                    announcementText.setText("");
                    fileUri = null;
                })
                .addOnFailureListener(e ->
                        Toast.makeText(getContext(), "Failed to post announcement", Toast.LENGTH_SHORT).show());
    }

    private void loadAnnouncements() {
        databaseRef.child("societies").child(societyCode).child("announcements")
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        announcementList.clear();
                        for (DataSnapshot ds : snapshot.getChildren()) {
                            Announcement ann = ds.getValue(Announcement.class);
                            announcementList.add(new AbstractMap.SimpleEntry<>(ds.getKey(), ann));
                        }
                        adapter.notifyDataSetChanged();
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Log.e(TAG, "Error loading announcements", error.toException());
                    }
                });
    }

    private class AnnouncementAdapter extends RecyclerView.Adapter<AnnouncementAdapter.ViewHolder> {

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView textView, timestampView;
            ImageView fileImagePreview;
            Button downloadPdfButton, deleteButton;

            ViewHolder(View itemView) {
                super(itemView);
                textView = itemView.findViewById(R.id.announcementTextView);
                timestampView = itemView.findViewById(R.id.announcementTimestampView);
                fileImagePreview = itemView.findViewById(R.id.fileImagePreview);
                downloadPdfButton = itemView.findViewById(R.id.downloadPdfButton);
                deleteButton = itemView.findViewById(R.id.deleteButton);
            }
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_announcement, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            Map.Entry<String, Announcement> entry = announcementList.get(position);
            Announcement announcement = entry.getValue();

            holder.textView.setText(announcement.text);
            holder.timestampView.setText(announcement.timestamp);
            holder.fileImagePreview.setVisibility(View.GONE);
            holder.downloadPdfButton.setVisibility(View.GONE);

            String fileUrl = announcement.fileUrl;

            if (fileUrl != null && !fileUrl.isEmpty()) {
                if (fileUrl.endsWith(".jpg") || fileUrl.endsWith(".jpeg") || fileUrl.endsWith(".png")) {
                    holder.fileImagePreview.setVisibility(View.VISIBLE);
                    Glide.with(holder.itemView.getContext()).load(fileUrl).into(holder.fileImagePreview);

                    holder.fileImagePreview.setOnClickListener(v -> {
                        Intent intent = new Intent(Intent.ACTION_VIEW);
                        intent.setDataAndType(Uri.parse(fileUrl), "image/*");
                        intent.setFlags(Intent.FLAG_ACTIVITY_NO_HISTORY | Intent.FLAG_GRANT_READ_URI_PERMISSION);
                        holder.itemView.getContext().startActivity(intent);
                    });

                } else if (fileUrl.endsWith(".pdf")) {
                    holder.downloadPdfButton.setVisibility(View.VISIBLE);
                    holder.downloadPdfButton.setOnClickListener(v -> {
                        Intent intent = new Intent(Intent.ACTION_VIEW);
                        intent.setDataAndType(Uri.parse(fileUrl), "application/pdf");
                        intent.setFlags(Intent.FLAG_ACTIVITY_NO_HISTORY | Intent.FLAG_GRANT_READ_URI_PERMISSION);
                        try {
                            holder.itemView.getContext().startActivity(intent);
                        } catch (Exception e) {
                            Toast.makeText(holder.itemView.getContext(), "No app found to open PDF", Toast.LENGTH_SHORT).show();
                        }
                    });
                }
            }

            holder.deleteButton.setOnClickListener(v -> {
                databaseRef.child("societies").child(societyCode).child("announcements")
                        .child(entry.getKey())
                        .removeValue()
                        .addOnSuccessListener(aVoid ->
                                Toast.makeText(getContext(), "Announcement deleted", Toast.LENGTH_SHORT).show())
                        .addOnFailureListener(e ->
                                Toast.makeText(getContext(), "Failed to delete", Toast.LENGTH_SHORT).show());
            });
        }

        @Override
        public int getItemCount() {
            return announcementList.size();
        }
    }
}

package com.example.urbaneaze.models.Admin;

import android.app.ProgressDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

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
import java.util.Date;
import java.util.Locale;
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

    private FirebaseAuth mAuth;
    private DatabaseReference databaseRef;

    private String societyCode;
    public static final String SUPABASE_URL = "https://emioewngkmxbnylxsaob.supabase.co";
    public static final String SUPABASE_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImVtaW9ld25na214Ym55bHhzYW9iIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NDI4NDg5NDEsImV4cCI6MjA1ODQyNDk0MX0.qpOpdFxuc-RU0bmDnwGloEjlOTknjCVIaMZv_5lRB_Q";
    public static final String SUPABASE_BUCKET = "urbaneaze"; // Make sure this matches your Supabase bucket name

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Initialize Firebase
        mAuth = FirebaseAuth.getInstance();
        databaseRef = FirebaseDatabase.getInstance().getReference();

        // Retrieve societyCode from session
        SharedPreferences sharedPreferences = requireActivity().getSharedPreferences("UserSession", getContext().MODE_PRIVATE);
        societyCode = sharedPreferences.getString("societyCode", "");

        if (societyCode == null || societyCode.isEmpty()) {
            Log.e(TAG, "Society code not found in session, trying to fetch again...");
            fetchSocietyCodeFromFirebase();
        }
    }

    private void fetchSocietyCodeFromFirebase() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            Log.e(TAG, "User not logged in!");
            return;
        }

        databaseRef.child("societies").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                for (DataSnapshot societySnapshot : snapshot.getChildren()) {
                    String societyCodeTemp = societySnapshot.getKey();
                    String adminId = societySnapshot.child("adminId").getValue(String.class);

                    if (adminId != null && adminId.equals(currentUser.getUid())) {
                        societyCode = societyCodeTemp;

                        // Save to SharedPreferences
                        SharedPreferences sharedPreferences = requireActivity().getSharedPreferences("UserSession", getContext().MODE_PRIVATE);
                        SharedPreferences.Editor editor = sharedPreferences.edit();
                        editor.putString("societyCode", societyCode);
                        editor.apply();

                        Log.d(TAG, "Fetched society code from Firebase: " + societyCode);
                        return;
                    }
                }
                Log.e(TAG, "No society found for this admin in Firebase.");
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "Error fetching society code from Firebase", error.toException());
            }
        });
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_admin_announcements, container, false);

        announcementText = view.findViewById(R.id.announcementText);
        uploadFileButton = view.findViewById(R.id.uploadFileButton);
        postAnnouncementButton = view.findViewById(R.id.postAnnouncementButton);

        uploadFileButton.setOnClickListener(v -> selectFile());
        postAnnouncementButton.setOnClickListener(v -> postAnnouncement());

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
            Toast.makeText(getContext(), "File selected: " + fileUri.getLastPathSegment(), Toast.LENGTH_SHORT).show();
        }
    }

    private void saveAnnouncementToFirebase(String text, String fileUrl) {
        if (societyCode == null || societyCode.isEmpty()) {
            Toast.makeText(getContext(), "Cannot post announcement. Society code is missing.", Toast.LENGTH_SHORT).show();
            Log.e(TAG, "Error: Society code is missing.");
            return;
        }

        // Generate unique announcement ID
        String announcementId = databaseRef.child("societies").child(societyCode).child("announcements").push().getKey();

        if (announcementId == null) {
            Toast.makeText(getContext(), "Error generating announcement ID", Toast.LENGTH_SHORT).show();
            Log.e(TAG, "Error generating announcement ID.");
            return;
        }

        // Get current timestamp
        String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());

        // Create Announcement Object
        Announcement announcement = new Announcement(text, fileUrl, timestamp);

        // Save to Firebase
        databaseRef.child("societies").child(societyCode).child("announcements").child(announcementId)
                .setValue(announcement)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(getContext(), "Announcement posted!", Toast.LENGTH_SHORT).show();
                    Log.d(TAG, "Announcement posted successfully: " + announcementId);
                    announcementText.setText("");  // Clear input field
                    fileUri = null;  // Reset file selection
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(getContext(), "Failed to post announcement", Toast.LENGTH_SHORT).show();
                    Log.e(TAG, "Error saving announcement", e);
                });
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

        // Modify the fileName and upload path to include the societyCode
        String fileName = UUID.randomUUID().toString();
        String uploadUrl = SUPABASE_URL + "/storage/v1/object/" + SUPABASE_BUCKET + "/Announcements/" + societyCode + "/" + fileName;

        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                // Open the file as an InputStream
                InputStream inputStream = getActivity().getContentResolver().openInputStream(fileUri);
                byte[] fileBytes = new byte[inputStream.available()];
                inputStream.read(fileBytes);
                inputStream.close();

                // Set up the HTTP client and the request to upload the file
                OkHttpClient client = new OkHttpClient();
                RequestBody requestBody = RequestBody.create(fileBytes, MediaType.parse("application/octet-stream"));
                Request request = new Request.Builder()
                        .url(uploadUrl)
                        .header("Authorization", "Bearer " + SUPABASE_KEY)
                        .header("Content-Type", "application/octet-stream")
                        .put(requestBody)
                        .build();

                // Make the request to upload the file
                Response response = client.newCall(request).execute();

                if (response.isSuccessful()) {
                    // Generate the file URL to save to Firebase
                    String fileUrl = SUPABASE_URL + "/storage/v1/object/public/" + SUPABASE_BUCKET + "/Announcements/" + societyCode + "/" + fileName;

                    // On successful upload, save the announcement to Firebase
                    requireActivity().runOnUiThread(() -> {
                        saveAnnouncementToFirebase(text, fileUrl);
                        progressDialog.dismiss();
                    });

                } else {
                    String errorResponse = response.body() != null ? response.body().string() : "No response body";
                    Log.e(TAG, "File upload failed: " + response.message() + " | Error: " + errorResponse);

                    // Display the error to the user
                    requireActivity().runOnUiThread(() -> {
                        Toast.makeText(getContext(), "File upload failed: " + errorResponse, Toast.LENGTH_LONG).show();
                        progressDialog.dismiss();
                    });
                }

            } catch (Exception e) {
                Log.e(TAG, "File Upload Error: ", e);

                // Handle the error case
                requireActivity().runOnUiThread(() -> {
                    Toast.makeText(getContext(), "File upload failed", Toast.LENGTH_SHORT).show();
                    progressDialog.dismiss();
                });
            }
        });
    }

}

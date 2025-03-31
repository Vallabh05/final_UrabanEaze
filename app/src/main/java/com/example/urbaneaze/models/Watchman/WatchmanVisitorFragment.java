package com.example.urbaneaze.models.Watchman;

import static com.example.urbaneaze.models.Admin.AdminAnnouncementFragment.SUPABASE_BUCKET;
import static com.example.urbaneaze.models.Admin.AdminAnnouncementFragment.SUPABASE_KEY;
import static com.example.urbaneaze.models.Admin.AdminAnnouncementFragment.SUPABASE_URL;

import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import com.example.urbaneaze.R;
import com.example.urbaneaze.models.Common.VisitorRequest;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;

import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.Executors;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class WatchmanVisitorFragment extends Fragment {

    private static final String TAG = "WatchmanVisitor";
    private EditText visitorName, visitorPhone, customPurpose;
    private TextView visitorFlatTextView;
    private Spinner visitorPurpose;
    private Button uploadImageButton, requestEntryButton;
    private Uri imageUri;
    private ProgressDialog progressDialog;
    private ImageView imagePreview;


    private FirebaseAuth mAuth;
    private DatabaseReference databaseRef;
    private String societyCode, watchmanId;
    private List<String> flatNumbers = new ArrayList<>();
    private ArrayAdapter<String> flatAdapter;
    private String selectedFlat = "";

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mAuth = FirebaseAuth.getInstance();
        databaseRef = FirebaseDatabase.getInstance().getReference();

        // Retrieve society code from SharedPreferences
        SharedPreferences sharedPreferences = requireActivity().getSharedPreferences("UserSession", getContext().MODE_PRIVATE);
        societyCode = sharedPreferences.getString("societyCode", "");  // Default is empty string if not found

        Log.d(TAG, "Retrieved societyCode: " + societyCode);

        watchmanId = mAuth.getCurrentUser() != null ? mAuth.getCurrentUser().getUid() : null;
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_watchman_visitor, container, false);

        visitorName = view.findViewById(R.id.visitorName);
        imagePreview = view.findViewById(R.id.imagePreview);
        visitorPhone = view.findViewById(R.id.visitorPhone);
        visitorPurpose = view.findViewById(R.id.visitorPurpose);
        customPurpose = view.findViewById(R.id.customPurpose);
        visitorFlatTextView = view.findViewById(R.id.visitorFlatTextView);
        uploadImageButton = view.findViewById(R.id.uploadImageButton);
        requestEntryButton = view.findViewById(R.id.requestEntryButton);

        uploadImageButton.setOnClickListener(v -> selectImage());
        requestEntryButton.setOnClickListener(v -> validateAndSubmitRequest());

        setupPurposeDropdown();
        fetchFlatNumbers();

        visitorFlatTextView.setOnClickListener(v -> showFlatSelectionDialog());

        return view;
    }

    private void showFlatSelectionDialog() {
        if (flatNumbers.isEmpty()) {
            fetchFlatNumbers(); // Ensure data is fetched before showing
            new Handler().postDelayed(this::showFlatSelectionDialog, 1000); // Delay to wait for fetch
            return;
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        LayoutInflater inflater = requireActivity().getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_searchable_spinner, null);
        builder.setView(dialogView);

        EditText searchFlat = dialogView.findViewById(R.id.searchFlat);
        ListView flatListView = dialogView.findViewById(R.id.flatListView);

        ArrayAdapter<String> searchAdapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_list_item_1, flatNumbers);
        flatListView.setAdapter(searchAdapter);

        AlertDialog dialog = builder.create();
        dialog.show();

        searchFlat.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchAdapter.getFilter().filter(s);
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        flatListView.setOnItemClickListener((parent, view, position, id) -> {
            selectedFlat = searchAdapter.getItem(position);
            visitorFlatTextView.setText(selectedFlat);
            dialog.dismiss();
        });
    }




    private void setupPurposeDropdown() {
        List<String> purposes = List.of("Delivery", "Guest", "Maintenance", "Electrician", "Plumber", "Other");
        ArrayAdapter<String> adapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_dropdown_item, purposes);
        visitorPurpose.setAdapter(adapter);

        visitorPurpose.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                customPurpose.setVisibility(purposes.get(position).equals("Other") ? View.VISIBLE : View.GONE);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void fetchFlatNumbers() {
        String path = "societies/" + societyCode + "/flats";
        Log.d(TAG, "Fetching from path: " + path);

        databaseRef.child("societies").child(societyCode).child("flats")
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        Log.d(TAG, "Firebase snapshot exists: " + snapshot.exists());

                        if (!snapshot.exists()) {
                            Log.e(TAG, "No flats found in Firebase at path: " + path);
                            return;
                        }

                        flatNumbers.clear();
                        for (DataSnapshot flatSnapshot : snapshot.getChildren()) {
                            String flatNumber = flatSnapshot.getKey();
                            Log.d(TAG, "Flat found: " + flatNumber);
                            flatNumbers.add(flatNumber);
                        }

                        Log.d(TAG, "Final flat list: " + flatNumbers);
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Log.e(TAG, "Error fetching flat numbers", error.toException());
                    }
                });
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 1 && resultCode == getActivity().RESULT_OK && data != null) {
            imageUri = data.getData();

            // Show the image preview
            imagePreview.setVisibility(View.VISIBLE); // Make the ImageView visible

            // Set the image in the ImageView
            imagePreview.setImageURI(imageUri);

            Log.d(TAG, "Image selected: " + imageUri.toString());
            uploadImageButton.setText("Image Selected"); // Optional: update button text after image selection
        }
    }




    private void validateAndSubmitRequest() {
        if (selectedFlat.isEmpty()) {
            Toast.makeText(getContext(), "Please select a valid flat", Toast.LENGTH_SHORT).show();
            return;
        }
        if (visitorName.getText().toString().isEmpty() || visitorPhone.getText().toString().isEmpty()) {
            Toast.makeText(getContext(), "Please fill in all fields", Toast.LENGTH_SHORT).show();
            return;
        }
        if (imageUri == null) {
            Toast.makeText(getContext(), "Please select an image", Toast.LENGTH_SHORT).show();
            return;
        }
        uploadVisitorImage(); // Proceed to upload if everything is valid
    }


    private void uploadVisitorImage() {
        if (imageUri == null) {
            Toast.makeText(getContext(), "Please select an image", Toast.LENGTH_SHORT).show();
            return;
        }

        progressDialog = new ProgressDialog(getContext());
        progressDialog.setMessage("Uploading visitor image...");
        progressDialog.show();

        String fileName = "visitor_" + UUID.randomUUID() + ".jpg";
        String uploadUrl = SUPABASE_URL + "/storage/v1/object/" + SUPABASE_BUCKET + "/visitors/" + fileName;

        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                InputStream inputStream = getActivity().getContentResolver().openInputStream(imageUri);
                byte[] fileBytes = new byte[inputStream.available()];
                inputStream.read(fileBytes);
                inputStream.close();

                OkHttpClient client = new OkHttpClient();
                RequestBody requestBody = RequestBody.create(fileBytes, MediaType.parse("image/jpeg"));
                Request request = new Request.Builder()
                        .url(uploadUrl)
                        .header("Authorization", "Bearer " + SUPABASE_KEY)
                        .header("Content-Type", "image/jpeg")
                        .put(requestBody)
                        .build();

                Response response = client.newCall(request).execute();

                if (response.isSuccessful()) {
                    String imageUrl = SUPABASE_URL + "/storage/v1/object/public/" + SUPABASE_BUCKET + "/visitors/" + fileName;
                    requireActivity().runOnUiThread(() -> {
                        saveVisitorRequest(imageUrl);
                        progressDialog.dismiss(); // Dismiss progress dialog on success
                    });
                } else {
                    Log.e(TAG, "Image upload failed: " + response.message());
                    requireActivity().runOnUiThread(() -> {
                        Toast.makeText(getContext(), "Image upload failed", Toast.LENGTH_SHORT).show();
                        progressDialog.dismiss(); // Dismiss progress dialog on failure
                    });
                }
            } catch (Exception e) {
                Log.e(TAG, "Image Upload Error: ", e);
                requireActivity().runOnUiThread(() -> {
                    Toast.makeText(getContext(), "Image upload failed", Toast.LENGTH_SHORT).show();
                    progressDialog.dismiss(); // Dismiss progress dialog on exception
                });
            }
        });
    }


    private void saveVisitorRequest(String imageUrl) {
        String visitorNameStr = visitorName.getText().toString().trim();
        String visitorPhoneStr = visitorPhone.getText().toString().trim();
        String purpose = visitorPurpose.getSelectedItem().toString();
        String flatSelected = selectedFlat;

        if (purpose.equals("Other")) {
            purpose = customPurpose.getText().toString().trim();
        }

        String requestId = databaseRef.child("visitorRequests").push().getKey();
        String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());

        if (requestId != null) {
            VisitorRequest visitor = new VisitorRequest(visitorNameStr, visitorPhoneStr, purpose, flatSelected, imageUrl,"pending", watchmanId, timestamp);

            databaseRef.child("societies").child(societyCode).child("visitorRequests").child(requestId)
                    .setValue(visitor)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(getContext(), "Visitor request sent successfully", Toast.LENGTH_SHORT).show();
                        clearFields();
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(getContext(), "Failed to send request", Toast.LENGTH_SHORT).show();
                        Log.e(TAG, "Error saving visitor request", e);
                    });
        }
    }

    private void clearFields() {
        visitorName.setText("");
        visitorPhone.setText("");
        customPurpose.setText("");
        visitorFlatTextView.setText("Select Flat"); // Reset to placeholder text
        visitorPurpose.setSelection(0); // Reset spinner
        imageUri = null; // Clear image selection
        // Hide the image preview when clearing fields
        imagePreview.setVisibility(View.GONE);
        imagePreview.setImageURI(null); // Optional: Clear the image
    }


    private void selectImage() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("image/*");
        startActivityForResult(intent, 1); // Request code 1 for image selection
    }

}

package com.example.urbaneaze.models.Watchman;

import android.app.ProgressDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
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
import com.example.urbaneaze.models.Login.Visitor;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;

import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.Executors;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class WatchmanVisitorFragment extends Fragment {

    private static final int PICK_IMAGE_REQUEST = 1;
    private static final String TAG = "WatchmanVisitor";
    private static final String SUPABASE_URL = "https://emioewngkmxbnylxsaob.supabase.co";
    private static final String SUPABASE_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImVtaW9ld25na214Ym55bHhzYW9iIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NDI4NDg5NDEsImV4cCI6MjA1ODQyNDk0MX0.qpOpdFxuc-RU0bmDnwGloEjlOTknjCVIaMZv_5lRB_Q";
    private static final String SUPABASE_BUCKET = "urbaneaze";

    private EditText visitorName, visitorPhone, customPurpose;
    private Spinner visitorPurpose;
    private Spinner visitorFlat;
    private Button uploadImageButton, requestEntryButton;
    private Uri imageUri;
    private ProgressDialog progressDialog;

    private FirebaseAuth mAuth;
    private DatabaseReference databaseRef;
    private String societyCode, watchmanId;
    private List<String> flatNumbers = new ArrayList<>();
    private ArrayAdapter<String> flatAdapter;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        mAuth = FirebaseAuth.getInstance();
        databaseRef = FirebaseDatabase.getInstance().getReference();

        SharedPreferences sharedPreferences = requireActivity().getSharedPreferences("UserSession", getContext().MODE_PRIVATE);
        societyCode = sharedPreferences.getString("societyCode", "");
        watchmanId = mAuth.getCurrentUser().getUid();
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_watchman_visitor, container, false);

        visitorName = view.findViewById(R.id.visitorName);
        visitorPhone = view.findViewById(R.id.visitorPhone);
        visitorPurpose = view.findViewById(R.id.visitorPurpose);
        customPurpose = view.findViewById(R.id.customPurpose);
        visitorFlat = view.findViewById(R.id.visitorFlatSpinner);
        uploadImageButton = view.findViewById(R.id.uploadImageButton);
        requestEntryButton = view.findViewById(R.id.requestEntryButton);

        uploadImageButton.setOnClickListener(v -> selectImage());
        requestEntryButton.setOnClickListener(v -> validateAndSubmitRequest());

        setupPurposeDropdown();
        fetchFlatNumbers();

        return view;
    }

    private void setupPurposeDropdown() {
        List<String> purposes = Arrays.asList("Delivery", "Guest", "Maintenance", "Electrician", "Plumber", "Other");
        ArrayAdapter<String> adapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_dropdown_item, purposes);
        visitorPurpose.setAdapter(adapter);

        visitorPurpose.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (purposes.get(position).equals("Other")) {
                    customPurpose.setVisibility(View.VISIBLE);
                } else {
                    customPurpose.setVisibility(View.GONE);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void fetchFlatNumbers() {
        databaseRef.child("societies").child(societyCode).child("flats")
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        flatNumbers.clear();
                        flatNumbers.add("Select Flat");
                        for (DataSnapshot flatSnapshot : snapshot.getChildren()) {
                            flatNumbers.add(flatSnapshot.getKey());
                        }
                        flatAdapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_item, flatNumbers);
                        flatAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                        visitorFlat.setAdapter(flatAdapter);
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Log.e(TAG, "Error fetching flat numbers", error.toException());
                    }
                });
    }

    private void validateAndSubmitRequest() {
        String flatSelected = visitorFlat.getSelectedItem().toString();

        if (flatSelected.equals("Select Flat")) {
            Toast.makeText(getContext(), "Please select a valid flat", Toast.LENGTH_SHORT).show();
            return;
        }

        if (visitorName.getText().toString().isEmpty()) {
            Toast.makeText(getContext(), "Please enter visitor name", Toast.LENGTH_SHORT).show();
            return;
        }

        if (visitorPhone.getText().toString().isEmpty()) {
            Toast.makeText(getContext(), "Please enter visitor phone number", Toast.LENGTH_SHORT).show();
            return;
        }

        if (imageUri == null) {
            Toast.makeText(getContext(), "Please select an image", Toast.LENGTH_SHORT).show();
            return;
        }

        uploadVisitorImage();
    }


    private void selectImage() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("image/*");
        startActivityForResult(intent, PICK_IMAGE_REQUEST);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == getActivity().RESULT_OK && data != null) {
            imageUri = data.getData();
            Toast.makeText(getContext(), "Image selected!", Toast.LENGTH_SHORT).show();
        }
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
                    requireActivity().runOnUiThread(() -> saveVisitorRequest(imageUrl));
                } else {
                    Log.e(TAG, "Image upload failed: " + response.message());
                    requireActivity().runOnUiThread(() -> {
                        Toast.makeText(getContext(), "Image upload failed", Toast.LENGTH_SHORT).show();
                        progressDialog.dismiss();
                    });
                }
            } catch (Exception e) {
                Log.e(TAG, "Image Upload Error: ", e);
                requireActivity().runOnUiThread(() -> {
                    Toast.makeText(getContext(), "Image upload failed", Toast.LENGTH_SHORT).show();
                    progressDialog.dismiss();
                });
            }
        });
    }

    private void saveVisitorRequest(String imageUrl) {
        String visitorId = databaseRef.child("societies").child(societyCode).child("visitor_requests").push().getKey();
        String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());

        if (visitorId == null) {
            Toast.makeText(getContext(), "Error generating request ID", Toast.LENGTH_SHORT).show();
            return;
        }

        String purpose = visitorPurpose.getSelectedItem().toString();
        if (purpose.equals("Other")) {
            purpose = customPurpose.getText().toString();
        }

        Visitor visitor = new Visitor(
                visitorName.getText().toString(),
                visitorPhone.getText().toString(),
                purpose,
                visitorFlat.getSelectedItem().toString(),
                imageUrl,
                "pending",
                watchmanId,
                timestamp
        );

        databaseRef.child("societies").child(societyCode).child("visitor_requests").child(visitorId)
                .setValue(visitor)
                .addOnSuccessListener(aVoid -> Toast.makeText(getContext(), "Visitor request sent!", Toast.LENGTH_SHORT).show());
    }
}
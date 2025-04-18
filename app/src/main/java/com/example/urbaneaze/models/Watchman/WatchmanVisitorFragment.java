    package com.example.urbaneaze.models.Watchman;

    import static com.example.urbaneaze.models.Admin.AdminAnnouncementFragment.SUPABASE_BUCKET;
    import static com.example.urbaneaze.models.Admin.AdminAnnouncementFragment.SUPABASE_KEY;
    import static com.example.urbaneaze.models.Admin.AdminAnnouncementFragment.SUPABASE_URL;

    import android.app.Activity;
    import android.app.AlertDialog;
    import android.app.ProgressDialog;
    import android.content.BroadcastReceiver;
    import android.content.Context;
    import android.content.Intent;
    import android.content.IntentFilter;
    import android.content.SharedPreferences;
    import android.content.pm.PackageManager;
    import android.net.Uri;
    import android.os.Build;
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
    import androidx.core.app.ActivityCompat;
    import androidx.core.content.ContextCompat;
    import androidx.fragment.app.Fragment;
    import com.example.urbaneaze.R;
    import com.example.urbaneaze.models.Common.BluetoothService;
    import com.example.urbaneaze.models.Common.VisitorRequest;
    import com.google.firebase.auth.FirebaseAuth;
    import com.google.firebase.database.*;
    import android.Manifest;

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
        private Button uploadImageButton, requestEntryButton, scanRFIDButton;
        private Uri imageUri;
        private ProgressDialog progressDialog;
        private ImageView imagePreview;

        private FirebaseAuth mAuth;
        private DatabaseReference databaseRef;
        private String societyCode, watchmanId;
        private List<String> flatNumbers = new ArrayList<>();
        private ArrayAdapter<String> flatAdapter;
        private String selectedFlat = "";
        private Switch guestHasCarSwitch;
        private EditText rfidTagField;
        private String selectedRFIDTag; // To store RFID tag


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
            guestHasCarSwitch = view.findViewById(R.id.guestHasCarSwitch);
            rfidTagField = view.findViewById(R.id.rfidTagField);
            scanRFIDButton = view.findViewById(R.id.scanRFIDButton);

            // Initially hide car switch and RFID field
            guestHasCarSwitch.setVisibility(View.GONE);
            rfidTagField.setVisibility(View.GONE);
            customPurpose.setVisibility(View.GONE);

            if (ContextCompat.checkSelfPermission(getContext(), Manifest.permission.READ_EXTERNAL_STORAGE)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(getActivity(),
                        new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, 1);
            }

            // Setup dropdown and spinner logic dynamically
            List<String> purposes = List.of("Delivery", "Guest", "Maintenance", "Electrician", "Plumber", "Other");
            ArrayAdapter<String> adapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_dropdown_item, purposes);
            visitorPurpose.setAdapter(adapter);

            visitorPurpose.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                    String selectedPurpose = purposes.get(position);
                    boolean isGuest = selectedPurpose.equalsIgnoreCase("Guest");
                    boolean isOther = selectedPurpose.equalsIgnoreCase("Other");

                    // Show/hide switch and RFID field based on "Guest" selection
                    guestHasCarSwitch.setVisibility(isGuest ? View.VISIBLE : View.GONE);
                    guestHasCarSwitch.setChecked(false);  // reset when switching
                    rfidTagField.setVisibility(View.GONE); // hide initially until switch is turned on

                    // Show/hide custom text based on "Other"
                    customPurpose.setVisibility(isOther ? View.VISIBLE : View.GONE);
                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) {}
            });

            guestHasCarSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
                rfidTagField.setVisibility(isChecked ? View.VISIBLE : View.GONE);
            });

            uploadImageButton.setOnClickListener(v -> selectImage());
            requestEntryButton.setOnClickListener(v -> validateAndSubmitRequest());
            scanRFIDButton.setOnClickListener(v -> startBluetoothScan());

            fetchFlatNumbers();

            visitorFlatTextView.setOnClickListener(v -> showFlatSelectionDialog());

            return view;
        }

        private void selectImage() {
            Intent intent = new Intent(Intent.ACTION_PICK, android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            intent.setType("image/*");
            startActivityForResult(intent, 100);  // 100 is the request code
        }

        @Override
        public void onActivityResult(int requestCode, int resultCode, Intent data) {
            super.onActivityResult(requestCode, resultCode, data);
            if (requestCode == 100 && resultCode == Activity.RESULT_OK && data != null) {
                imageUri = data.getData();
                imagePreview.setImageURI(imageUri);  // Show selected image in ImageView
            }
        }

        private void startBluetoothScan() {
            // Start the Bluetooth service to scan for RFID tags
            Intent bluetoothIntent = new Intent(requireContext(), BluetoothService.class);
            requireContext().startService(bluetoothIntent);
        }

        // Receiver to handle scanned RFID tag
        private final BroadcastReceiver rfidReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                if ("RFID_TAG_RECEIVED".equals(intent.getAction())) {
                    String scannedRFID = intent.getStringExtra("rfid_tag");
                    if (scannedRFID != null) {
                        selectedRFIDTag = scannedRFID;
                        rfidTagField.setText(scannedRFID);
                        Toast.makeText(getContext(), "RFID Tag Scanned: " + scannedRFID, Toast.LENGTH_SHORT).show();
                    }
                }
            }
        };

        @Override
        public void onResume() {
            super.onResume();
            IntentFilter filter = new IntentFilter("RFID_TAG_RECEIVED");

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                requireContext().registerReceiver(rfidReceiver, filter, Context.RECEIVER_NOT_EXPORTED);
            } else {
                ContextCompat.registerReceiver(requireContext(), rfidReceiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED);
            }
        }





        @Override
        public void onPause() {
            super.onPause();
            // Unregister receiver when fragment is paused
            requireContext().unregisterReceiver(rfidReceiver);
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

        private void fetchFlatNumbers() {
            String path = "societies/" + societyCode + "/flats";
            Log.d(TAG, "Fetching from path: " + path);

            databaseRef.child("societies").child(societyCode).child("flats")
                    .addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot snapshot) {
                            Log.d(TAG, "Firebase snapshot exists: " + snapshot.exists());

                            if (!snapshot.exists()) {
                                Toast.makeText(getContext(), "No flats found for this society", Toast.LENGTH_SHORT).show();
                                return;
                            }

                            flatNumbers.clear();
                            DatabaseReference usersRef = databaseRef.child("Users");

                            usersRef.orderByChild("societyCode").equalTo(societyCode)
                                    .addListenerForSingleValueEvent(new ValueEventListener() {
                                        @Override
                                        public void onDataChange(@NonNull DataSnapshot userSnapshot) {
                                            for (DataSnapshot user : userSnapshot.getChildren()) {
                                                String occupancy = user.child("occupancy").getValue(String.class);
                                                if ("Owner".equalsIgnoreCase(occupancy)) {
                                                    String flatNumber = user.child("flatNumber").getValue(String.class);
                                                    String name = user.child("name").getValue(String.class);
                                                    if (flatNumber != null && name != null) {
                                                        flatNumbers.add(flatNumber + " - " + name);
                                                    }
                                                }
                                            }
                                        }

                                        @Override
                                        public void onCancelled(@NonNull DatabaseError error) {
                                            Toast.makeText(getContext(), "Failed to fetch users: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                                        }
                                    });


                            // Notify adapter if needed
                        }

                        @Override
                        public void onCancelled(@NonNull DatabaseError error) {
                            Toast.makeText(getContext(), "Failed to fetch flats: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });
        }
        private void validateAndSubmitRequest() {
            String name = visitorName.getText().toString().trim();
            String phone = visitorPhone.getText().toString().trim();
            String purpose = visitorPurpose.getSelectedItem().toString();
            String flat = selectedFlat;
            String customPurposeText = customPurpose.getText().toString().trim();
            boolean hasCar = guestHasCarSwitch.isChecked();
            String rfidTag = selectedRFIDTag != null ? selectedRFIDTag : rfidTagField.getText().toString().trim();

            if (name.isEmpty() || phone.isEmpty() || flat.isEmpty() || (guestHasCarSwitch.getVisibility() == View.VISIBLE && guestHasCarSwitch.isChecked() && rfidTag.isEmpty())) {
                Toast.makeText(getContext(), "Please fill all required fields", Toast.LENGTH_SHORT).show();
                return;
            }

            uploadVisitorImage(); // Proceed to upload if everything is valid

            Toast.makeText(getContext(), "Entry request submitted", Toast.LENGTH_SHORT).show();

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
                            progressDialog.dismiss();
                            resetForm(); // Reset form after successful upload
                        });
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
            String name = visitorName.getText().toString().trim();
            String phone = visitorPhone.getText().toString().trim();
            String purpose = visitorPurpose.getSelectedItem().toString();
            String flat = selectedFlat.replaceAll("[^0-9]", "");
            String customPurposeText = customPurpose.getText().toString().trim();
            boolean hasCar = guestHasCarSwitch.isChecked();
            String rfidTag = selectedRFIDTag != null ? selectedRFIDTag : rfidTagField.getText().toString().trim();
            String finalPurpose = purpose.equals("Other") ? customPurposeText : purpose;
            String timestamp = getCurrentDateTime();
            String entryId = databaseRef.child("visitorRequests").child(societyCode).push().getKey();
            // Default status set to "Pending" for new requests
            String status = "Pending";

            Log.d(TAG, "Saving Visitor: " + name + ", " + phone + ", " + purpose);


            VisitorRequest visitorRequest = new VisitorRequest(name, phone, finalPurpose, flat, customPurposeText, hasCar, rfidTag, imageUrl, status, watchmanId, timestamp);
            if (entryId != null) {
                databaseRef.child("societies").child(societyCode).child("visitorRequests").child(entryId)
                        .setValue(visitorRequest)
                        .addOnSuccessListener(aVoid -> {
                            Toast.makeText(getContext(), "Visitor entry submitted successfully", Toast.LENGTH_SHORT).show();
                            resetForm(); // ✅ Safe to reset here
                        })
                        .addOnFailureListener(e ->
                                Toast.makeText(getContext(), "Failed to submit entry", Toast.LENGTH_SHORT).show());
            }
        }


        private String getCurrentDateTime() {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
                return sdf.format(new Date());
            }

            private void resetForm() {
                visitorName.setText("");
                visitorPhone.setText("");
                visitorPurpose.setSelection(0);
                customPurpose.setText("");
                visitorFlatTextView.setText("");
                imagePreview.setImageDrawable(null);
                rfidTagField.setText("");
                guestHasCarSwitch.setChecked(false);
                imageUri = null;
            }
        }

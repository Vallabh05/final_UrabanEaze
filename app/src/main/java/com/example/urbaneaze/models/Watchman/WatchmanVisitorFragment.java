package com.example.urbaneaze.models.Watchman;

import static com.example.urbaneaze.models.Admin.AdminAnnouncementFragment.SUPABASE_BUCKET;
import static com.example.urbaneaze.models.Admin.AdminAnnouncementFragment.SUPABASE_KEY;
import static com.example.urbaneaze.models.Admin.AdminAnnouncementFragment.SUPABASE_URL;

import android.app.AlertDialog;
import android.content.*;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.os.IBinder;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.*;
import android.widget.*;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import android.content.pm.PackageManager;

import com.example.urbaneaze.R;
import com.example.urbaneaze.models.Common.VisitorRequest;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.Executors;

import okhttp3.*;

public class WatchmanVisitorFragment extends Fragment {

    private CarEntryService.MyServiceInterface myService;
    private boolean isBound = false;
    private String currentRfid = "";
    private static final String TAG = "WatchmanVisitor";
    private EditText visitorName, visitorPhone, customPurpose,etCarNumber;
    private TextView visitorFlatTextView;
    private Spinner visitorPurpose;
    private Button uploadImageButton, requestEntryButton;
    private Uri imageUri;
    private AlertDialog progressDialog;
    private ImageView imagePreview;
    private FirebaseAuth mAuth;
    private DatabaseReference databaseRef;
    private String societyCode, watchmanId;
    // ✅ BUG-24 fix: singleton OkHttpClient — reused across all uploads
    private static final OkHttpClient HTTP_CLIENT = new OkHttpClient();
    private List<String> flatNumbers = new ArrayList<>();
    private String selectedFlat = "";
    private Switch guestHasCarSwitch;
    private EditText rfidTagField;
    private String selectedRFIDTag;

    // Toast Notification
    private DatabaseReference visitorLogRef;
    private ChildEventListener visitorLogListener;
    private final Set<String> shownVisitorIds = new HashSet<>();
    private CarEntryActivity hostingActivity;
    private final DatabaseReference rootRef = FirebaseDatabase.getInstance().getReference();


    private final ServiceConnection connection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            myService = (CarEntryService.MyServiceInterface) service;
            isBound = true;

            // Optional: Get current RFID
            currentRfid = myService.getRfid();
            updateUI(currentRfid); // Display initial value

            // Register listener for RFID changes
            myService.registerRfidChangeListener(rfidChangeListener);
        }
        @Override
        public void onServiceDisconnected(ComponentName name) {
            isBound = false;
            myService = null;
        }
    };

    private final CarEntryService.RfidChangeListener rfidChangeListener = new CarEntryService.RfidChangeListener() {
        @Override
        public void onRfidChanged(String newRfid) {
            requireActivity().runOnUiThread(() -> {
                currentRfid = newRfid;
                updateUI(newRfid);
            });
        }
    };
    // ✅ BUG-06 fix: ActivityResultLauncher replaces deprecated startActivityForResult
    private final ActivityResultLauncher<String> imagePickerLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    imageUri = uri;
                    if (imagePreview != null) imagePreview.setImageURI(uri);
                }
            });

    @Override
    public void onStart() {
        super.onStart();
        Intent intent = new Intent(requireContext(), CarEntryService.class);
        requireActivity().bindService(intent, connection, Context.BIND_AUTO_CREATE);
    }

    @Override
    public void onStop() {
        super.onStop();
        if (isBound && myService != null) {
            myService.unregisterRfidChangeListener(rfidChangeListener);
            requireActivity().unbindService(connection);
            isBound = false;
        }
    }

    private void updateUI(String rfid) {
        rfidTagField.setText(rfid);
        // Update your TextView or any UI component with the new RFID value
        Log.d("YourFragment", "RFID Updated: " + rfid);
    }


    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mAuth = FirebaseAuth.getInstance();
        databaseRef = FirebaseDatabase.getInstance().getReference();

        SharedPreferences prefs = requireActivity().getSharedPreferences("UserSession", Context.MODE_PRIVATE);
        societyCode = prefs.getString("societyCode", "");
        watchmanId = mAuth.getCurrentUser() != null ? mAuth.getCurrentUser().getUid() : null;
    }

    @Override
    public void onResume() {
        super.onResume();
        attachVisitorLogListener();
    }

    @Override
    public void onPause() {
        super.onPause();
        detachVisitorLogListener();
    }

        @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_watchman_visitor, container, false);

        visitorName = view.findViewById(R.id.visitorName);
        visitorPhone = view.findViewById(R.id.visitorPhone);
        visitorPurpose = view.findViewById(R.id.visitorPurpose);
        customPurpose = view.findViewById(R.id.customPurpose);
        visitorFlatTextView = view.findViewById(R.id.visitorFlatTextView);
        uploadImageButton = view.findViewById(R.id.uploadImageButton);
        requestEntryButton = view.findViewById(R.id.requestEntryButton);
        guestHasCarSwitch = view.findViewById(R.id.guestHasCarSwitch);
        rfidTagField = view.findViewById(R.id.rfidTagField);
        imagePreview = view.findViewById(R.id.imagePreview);
        etCarNumber = view.findViewById(R.id.etCarNumber);

        guestHasCarSwitch.setVisibility(View.GONE);
        rfidTagField.setVisibility(View.GONE);
        customPurpose.setVisibility(View.GONE);

        if (ContextCompat.checkSelfPermission(requireContext(), android.Manifest.permission.READ_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(requireActivity(),
                    new String[]{android.Manifest.permission.READ_EXTERNAL_STORAGE}, 1);
        }

        List<String> purposes = Arrays.asList("Delivery", "Guest", "Maintenance", "Electrician", "Plumber", "Other");
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_dropdown_item, purposes);
        visitorPurpose.setAdapter(adapter);

        visitorPurpose.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) {
                String selected = purposes.get(pos);
                boolean isGuest = selected.equalsIgnoreCase("Guest");
                boolean isOther = selected.equalsIgnoreCase("Other");
                guestHasCarSwitch.setVisibility(isGuest ? View.VISIBLE : View.GONE);
                rfidTagField.setVisibility(View.GONE);
                customPurpose.setVisibility(isOther ? View.VISIBLE : View.GONE);
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });

        guestHasCarSwitch.setOnCheckedChangeListener((b, checked) -> {
            rfidTagField.setVisibility(checked ? View.VISIBLE : View.GONE);
            etCarNumber.setVisibility(checked ? View.VISIBLE : View.GONE);

        });

        uploadImageButton.setOnClickListener(v -> imagePickerLauncher.launch("image/*"));
        requestEntryButton.setOnClickListener(v -> validateAndSubmitRequest());
        visitorFlatTextView.setOnClickListener(v -> showFlatSelectionDialog());

        fetchFlatNumbers();
        return view;
    }


    private void fetchFlatNumbers() {
        // ✅ BUG-14 fix: fetch from societies/{code}/members so ALL approved members appear
        // (not just "Owner" occupancy — Tenants were excluded before, making their flats unselectable)
        databaseRef.child("societies").child(societyCode).child("members")
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override public void onDataChange(@NonNull DataSnapshot snapshot) {
                        flatNumbers.clear();
                        for (DataSnapshot memberSnap : snapshot.getChildren()) {
                            String role = memberSnap.child("role").getValue(String.class);
                            // Skip watchmen — they don't have a residential flat
                            if ("watchman".equalsIgnoreCase(role)) continue;
                            String flat = memberSnap.child("flatNumber").getValue(String.class);
                            String name = memberSnap.child("username").getValue(String.class);
                            if (flat != null && name != null) {
                                flatNumbers.add(flat + " - " + name);
                            }
                        }
                    }
                    @Override public void onCancelled(@NonNull DatabaseError error) {}
                });
    }




    private void showFlatSelectionDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_searchable_spinner, null);
        builder.setView(dialogView);

        EditText searchFlat = dialogView.findViewById(R.id.searchFlat);
        ListView flatListView = dialogView.findViewById(R.id.flatListView);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_list_item_1, flatNumbers);
        flatListView.setAdapter(adapter);

        AlertDialog dialog = builder.create();
        dialog.show();

        searchFlat.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                adapter.getFilter().filter(s);
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        flatListView.setOnItemClickListener((parent, view, position, id) -> {
            selectedFlat = adapter.getItem(position);
            visitorFlatTextView.setText(selectedFlat);
            dialog.dismiss();
        });
    }

    private void validateAndSubmitRequest() {
        String name = visitorName.getText().toString().trim();
        String phone = visitorPhone.getText().toString().trim();
        String purpose = visitorPurpose.getSelectedItem().toString();
        String customPurposeText = customPurpose.getText().toString().trim();
        String flat = selectedFlat;
        boolean hasCar = guestHasCarSwitch.isChecked();
        String rfid = selectedRFIDTag != null ? selectedRFIDTag : rfidTagField.getText().toString().trim();

        if (name.isEmpty() || phone.isEmpty() || flat.isEmpty()
                || (guestHasCarSwitch.getVisibility() == View.VISIBLE && hasCar && rfid.isEmpty())) {
            Toast.makeText(getContext(), "Please fill all required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        if (purpose.equals("Other") && customPurposeText.isEmpty()) {
            Toast.makeText(getContext(), "Please specify a custom purpose", Toast.LENGTH_SHORT).show();
            return;
        }

        if (imageUri == null) {
            Toast.makeText(getContext(), "Please select an image", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!hasCar) {
            // Directly upload visitor request without assigning RFID
            uploadVisitorImage();
        } else {
            // Proceed with assigning RFID tag and then uploading image
            assignTagAndUploadImage(rfid);
        }
    }


    private void assignTagAndUploadImage(String rfid) {
        String carNumber = etCarNumber.getText().toString().trim().toUpperCase(); // ensure uppercase for matching

        if (rfid.isEmpty() || carNumber.isEmpty()) {
            Toast.makeText(requireContext(), "RFID and Car Number are required", Toast.LENGTH_SHORT).show();
            return;
        }

        DatabaseReference tagRef = rootRef.child("societies").child(societyCode).child("CarRFIDTags").child(rfid);
        tagRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot tagSnap) {
                if (tagSnap.exists()) {
                    Toast.makeText(requireContext(), "RFID already assigned to a car", Toast.LENGTH_SHORT).show();
                } else {
                    // Directly assign the RFID tag with car number
                    Map<String, Object> data = new HashMap<>();
                    data.put("carNumber", carNumber);
                    data.put("ownerName", ""); // Optionally set a placeholder or remove if unnecessary

                    tagRef.setValue(data).addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            Toast.makeText(requireContext(), "Tag assigned successfully", Toast.LENGTH_SHORT).show();
                            uploadVisitorImage(); // Call this only if RFID assignment is successful
                        } else {
                            Toast.makeText(requireContext(), "Failed to assign tag", Toast.LENGTH_SHORT).show();
                        }
                    });
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                Toast.makeText(requireContext(), "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }


    private void uploadVisitorImage() {
        // ✅ BUG-05 fix: use AlertDialog with ProgressBar instead of deprecated ProgressDialog
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setMessage("Uploading visitor image...");
        builder.setCancelable(false);
        View progressView = LayoutInflater.from(requireContext())
                .inflate(android.R.layout.activity_list_item, null);
        builder.setView(new android.widget.ProgressBar(requireContext()));
        progressDialog = builder.create();
        progressDialog.show();

        String fileName = "visitor_" + UUID.randomUUID() + ".jpg";
        String uploadUrl = SUPABASE_URL + "/storage/v1/object/" + SUPABASE_BUCKET + "/visitors/" + fileName;

        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                // ✅ BUG-09 fix: proper stream reading into ByteArrayOutputStream
                InputStream inputStream = requireContext().getContentResolver().openInputStream(imageUri);
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                byte[] buffer = new byte[4096];
                int bytesRead;
                while ((bytesRead = inputStream.read(buffer)) != -1) {
                    baos.write(buffer, 0, bytesRead);
                }
                inputStream.close();
                byte[] fileBytes = baos.toByteArray();

                // ✅ BUG-24 fix: reuse singleton instead of creating a new instance per upload
                RequestBody requestBody = RequestBody.create(fileBytes, MediaType.parse("image/jpeg"));
                Request request = new Request.Builder()
                        .url(uploadUrl)
                        .header("Authorization", "Bearer " + SUPABASE_KEY)
                        .header("Content-Type", "image/jpeg")
                        .put(requestBody)
                        .build();

                Response response = HTTP_CLIENT.newCall(request).execute();
                if (response.isSuccessful()) {
                    String imageUrl = SUPABASE_URL + "/storage/v1/object/public/" + SUPABASE_BUCKET + "/visitors/" + fileName;
                    // ✅ BUG-10 fix: check isAdded() before calling requireActivity() from background
                    if (isAdded()) {
                        requireActivity().runOnUiThread(() -> {
                            if (progressDialog != null && progressDialog.isShowing()) progressDialog.dismiss();
                            saveVisitorRequest(imageUrl);
                        });
                    }
                } else {
                    throw new Exception("Upload failed: " + response.message());
                }
            } catch (Exception e) {
                Log.e(TAG, "Upload error", e);
                if (isAdded()) {
                    requireActivity().runOnUiThread(() -> {
                        if (progressDialog != null && progressDialog.isShowing()) progressDialog.dismiss();
                        Toast.makeText(getContext(), "Image upload failed", Toast.LENGTH_SHORT).show();
                    });
                }
            }
        });
    }

    private void saveVisitorRequest(String imageUrl) {
        String name = visitorName.getText().toString().trim();
        String phone = visitorPhone.getText().toString().trim();
        String purpose = visitorPurpose.getSelectedItem().toString();
        // ✅ BUG-15 fix: selectedFlat is "101 - John", split on " - " to preserve full flat number
        // Old code did replaceAll("[^0-9]","") which turned "A-101" into "101" — broken for alphanumeric flats
        String flat = selectedFlat.contains(" - ")
                ? selectedFlat.split(" - ")[0].trim()
                : selectedFlat.trim();
        String customPurposeText = customPurpose.getText().toString().trim();
        boolean hasCar = guestHasCarSwitch.isChecked();
        String rfidTag = selectedRFIDTag != null ? selectedRFIDTag : rfidTagField.getText().toString().trim();
        String finalPurpose = purpose.equals("Other") ? customPurposeText : purpose;

        long timestamp = System.currentTimeMillis();
        String timestampString = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());

        String entryId = databaseRef.child("societies").child(societyCode).child("visitorLogs").push().getKey();
        String status = "Pending";

        VisitorRequest request = new VisitorRequest(
                name, phone, finalPurpose, flat, customPurposeText,
                hasCar, rfidTag, imageUrl, status, watchmanId,
                timestamp, timestampString
        );

        if (entryId != null) {
            databaseRef.child("societies").child(societyCode).child("visitorLogs").child(entryId)
                    .setValue(request)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(getContext(), "Visitor entry submitted", Toast.LENGTH_SHORT).show();
                        resetForm();
                    })
                    .addOnFailureListener(e -> Toast.makeText(getContext(), "Failed to submit entry", Toast.LENGTH_SHORT).show());
        }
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

    // Toast notification logic
    private void attachVisitorLogListener() {
        if (societyCode == null || watchmanId == null) return;

        visitorLogRef = databaseRef.child("societies").child(societyCode).child("visitorLogs");

        visitorLogListener = new ChildEventListener() {
            @Override
            public void onChildChanged(@NonNull DataSnapshot snapshot, @Nullable String previousChildName) {
                String id = snapshot.getKey();
                String status = snapshot.child("status").getValue(String.class);
                String name = snapshot.child("name").getValue(String.class);
                String wmId = snapshot.child("watchmanId").getValue(String.class);

                if (id == null || status == null || name == null || wmId == null) return;
                if (!watchmanId.equals(wmId)) return;
                if (shownVisitorIds.contains(id)) return;

                if (status.equalsIgnoreCase("approved") || status.equalsIgnoreCase("rejected")) {
                    shownVisitorIds.add(id);
                    showStyledToast(name + " was " + status, status.equalsIgnoreCase("approved"));
                }
            }

            @Override public void onChildAdded(@NonNull DataSnapshot snapshot, @Nullable String previousChildName) {}
            @Override public void onChildRemoved(@NonNull DataSnapshot snapshot) {}
            @Override public void onChildMoved(@NonNull DataSnapshot snapshot, @Nullable String previousChildName) {}
            @Override public void onCancelled(@NonNull DatabaseError error) {}
        };

        visitorLogRef.addChildEventListener(visitorLogListener);
    }

    private void detachVisitorLogListener() {
        if (visitorLogRef != null && visitorLogListener != null) {
            visitorLogRef.removeEventListener(visitorLogListener);
        }
    }

    private void showStyledToast(String message, boolean approved) {
        LayoutInflater inflater = getLayoutInflater();
        View layout = inflater.inflate(R.layout.custom_toast, null);

        TextView toastText = layout.findViewById(R.id.toastMessage);
        ImageView toastIcon = layout.findViewById(R.id.toastIcon);

        toastText.setText(message);
        toastIcon.setImageResource(approved ? R.drawable.ic_check_circle : R.drawable.ic_close_circle);
        toastIcon.setColorFilter(approved ? Color.parseColor("#4CAF50") : Color.parseColor("#F44336"));

        Toast toast = new Toast(requireContext());
        toast.setDuration(Toast.LENGTH_LONG); // better for longer messages
        toast.setView(layout);

        int marginBottomPx = (int) (50 * getResources().getDisplayMetrics().density);
        toast.setGravity(Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL, 0, marginBottomPx);

        toast.show();
    }




}

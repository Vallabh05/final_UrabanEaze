package com.example.urbaneaze.models.Watchman;

import android.Manifest;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import com.example.urbaneaze.R;
import com.example.urbaneaze.models.Common.VisitorLogsActivity;
import com.example.urbaneaze.models.Common.VisitorRequest;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;

import java.util.Set;
import java.util.HashSet;

public class WatchmenHomeFragment extends Fragment {

    private String societyCode;
    private boolean hasStartedService = false;
    private static final int REQUEST_BLUETOOTH_PERMISSION = 1001;
    private DatabaseReference visitorRequestRef;
    private final Set<String> shownVisitorIds = new HashSet<>();

    public WatchmenHomeFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_watchmen_home, container, false);

        // Set watchman name in header
        TextView tvWatchmanHome = view.findViewById(R.id.tvWatchmanHome);
        SharedPreferences session = requireActivity().getSharedPreferences("UserSession", 0);
        String name = session.getString("name", "Watchman");
        tvWatchmanHome.setText("Welcome, " + name);

        CardView cardFacilityBooking = view.findViewById(R.id.cardFacilityBooking);
        CardView cardShowCarLogs = view.findViewById(R.id.cardShowCarLogs);
        CardView cardCarLogs = view.findViewById(R.id.cardCarLogs);
        CardView visitorLogsCard = view.findViewById(R.id.cardViewVisitorLogs);

        visitorLogsCard.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), VisitorLogsActivity.class);
            startActivity(intent);
        });

        if (!hasStartedService) {
            fetchSocietyCodeAndStartService();
        }

        cardFacilityBooking.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), WatchmanFacilityBookingActivity.class);
            startActivity(intent);
        });

        cardShowCarLogs.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), CarLogsActivity.class);
            intent.putExtra("societyCode", societyCode);
            startActivity(intent);
        });

        cardCarLogs.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), CarEntryActivity.class);
            startActivity(intent);
        });

        return view;
    }

    // ✅ BUG-23 fix: getRunningServices() is deprecated on API 26+.
    // CarEntryService is already started by WatchmanDashboardActivity on launch,
    // so we track it with the hasStartedService flag instead of querying ActivityManager.
    private boolean isServiceRunning(Class<?> serviceClass) {
        return hasStartedService;
    }

    private boolean isHC05Connected() {
        BluetoothAdapter bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
        if (bluetoothAdapter == null || !bluetoothAdapter.isEnabled()) return false;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(requireContext(), "Bluetooth permission not granted", Toast.LENGTH_SHORT).show();
                return false;
            }
        }

        Set<BluetoothDevice> pairedDevices = bluetoothAdapter.getBondedDevices();
        for (BluetoothDevice device : pairedDevices) {
            if ("HC-05".equalsIgnoreCase(device.getName())) {
                return true;
            }
        }
        return false;
    }

    private void fetchSocietyCodeAndStartService() {
        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        DatabaseReference userRef = FirebaseDatabase.getInstance().getReference("Users").child(userId);

        userRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                if (snapshot.exists() && "watchman".equals(snapshot.child("role").getValue(String.class))) {
                    societyCode = snapshot.child("societyCode").getValue(String.class);

                    if (isHC05Connected() && !isServiceRunning(CarEntryService.class)) {
                        Intent serviceIntent = new Intent(requireContext(), CarEntryService.class);
                        serviceIntent.putExtra("societyCode", societyCode);
                        ContextCompat.startForegroundService(requireContext(), serviceIntent);
                        hasStartedService = true;
                    }
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                Toast.makeText(getContext(), "Failed to fetch societyCode", Toast.LENGTH_SHORT).show();
            }
        });
    }


}

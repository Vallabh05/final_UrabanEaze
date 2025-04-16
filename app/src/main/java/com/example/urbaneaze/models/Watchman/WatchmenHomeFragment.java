package com.example.urbaneaze.models.Watchman;

import android.Manifest;
import android.app.ActivityManager;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;

import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.example.urbaneaze.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;

import java.util.Set;

public class WatchmenHomeFragment extends Fragment {

    private String societyCode;
    private boolean hasStartedService = false;
    private static final int REQUEST_BLUETOOTH_PERMISSION = 1001;

    public WatchmenHomeFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_watchmen_home, container, false);

        Button btnFacilityBooking = view.findViewById(R.id.btnFacilityBooking);
        Button btnShowCarLogs = view.findViewById(R.id.btnShowCarLogs);
        Button btnCarLogs = view.findViewById(R.id.btnCarLogs);

        if (!hasStartedService) {
            fetchSocietyCodeAndStartService();
        }

        btnFacilityBooking.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), WatchmanFacilityBookingActivity.class);
            startActivity(intent);
        });

        btnShowCarLogs.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), CarLogsActivity.class);
            startActivity(intent);
        });

        btnCarLogs.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), CarEntryActivity.class);
            startActivity(intent);
        });

        return view;
    }

    private boolean isServiceRunning(Class<?> serviceClass) {
        ActivityManager manager = (ActivityManager) requireContext().getSystemService(Context.ACTIVITY_SERVICE);
        for (ActivityManager.RunningServiceInfo service : manager.getRunningServices(Integer.MAX_VALUE)) {
            if (serviceClass.getName().equals(service.service.getClassName())) {
                return true;
            }
        }
        return false;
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

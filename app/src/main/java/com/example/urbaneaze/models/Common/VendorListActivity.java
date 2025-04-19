package com.example.urbaneaze.models.Common;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.urbaneaze.R;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class VendorListActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private List<Vendor> vendorList;
    private VendorAdapter adapter;
    private DatabaseReference vendorRef;
    private String societyCode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vendor_list);

        recyclerView = findViewById(R.id.recyclerViewVendors);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        vendorList = new ArrayList<>();
        adapter = new VendorAdapter(vendorList);
        recyclerView.setAdapter(adapter);

        // Get user info from SharedPreferences
        SharedPreferences sharedPreferences = getSharedPreferences("UserSession", Context.MODE_PRIVATE);
        societyCode = sharedPreferences.getString("societyCode", "");
        vendorRef = FirebaseDatabase.getInstance().getReference("societies").child(societyCode).child("Vendors");

        fetchVendors();
    }

    private void fetchVendors() {
        vendorRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                vendorList.clear();
                for (DataSnapshot snap : snapshot.getChildren()) {
                    Vendor vendor = snap.getValue(Vendor.class);
                    vendorList.add(vendor);
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(VendorListActivity.this, "Failed to load vendors", Toast.LENGTH_SHORT).show();
            }
        });
    }
}

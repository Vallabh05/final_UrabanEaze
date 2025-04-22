package com.example.urbaneaze.models.Common;

import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.urbaneaze.R;

import java.util.List;

public class VendorAdapter extends RecyclerView.Adapter<VendorAdapter.VendorViewHolder> {
    private List<Vendor> vendorList;

    public VendorAdapter(List<Vendor> vendorList) {
        this.vendorList = vendorList;
    }

    @NonNull
    @Override
    public VendorViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.vendor_card, parent, false);
        return new VendorViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull VendorViewHolder holder, int position) {
        Vendor vendor = vendorList.get(position);
        holder.name.setText(vendor.name);
        holder.phone.setText("Phone: " + vendor.phone);
        holder.occupation.setText("Occupation: " + vendor.occupation);

        // 🆕 Contact Button Logic
        holder.contactButton.setOnClickListener(v -> {
            String phoneNumber = vendor.phone.trim();
            if (!phoneNumber.isEmpty()) {
                Intent intent = new Intent(Intent.ACTION_DIAL);
                intent.setData(Uri.parse("tel:" + phoneNumber));
                v.getContext().startActivity(intent);
            }
        });
    }

    @Override
    public int getItemCount() {
        return vendorList.size();
    }

    public static class VendorViewHolder extends RecyclerView.ViewHolder {
        TextView name, phone, occupation;
        Button contactButton;

        public VendorViewHolder(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.tvVendorName);
            phone = itemView.findViewById(R.id.tvVendorPhone);
            occupation = itemView.findViewById(R.id.tvVendorOccupation);
            contactButton = itemView.findViewById(R.id.btnContactVendor); // 🆕
        }
    }
}

package com.example.urbaneaze.models.Common;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.urbaneaze.R;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.List;

public class VisitorAdapter extends RecyclerView.Adapter<VisitorAdapter.VisitorViewHolder> {

    private List<VisitorRequest> visitorList;
    private String societyCode;
    private Context context;

    public VisitorAdapter(Context context, List<VisitorRequest> visitorList) {
        this.context = context;
        this.visitorList = visitorList;

        // Retrieve societyCode from SharedPreferences
        SharedPreferences sharedPreferences = context.getSharedPreferences("UserSession", Context.MODE_PRIVATE);
        societyCode = sharedPreferences.getString("societyCode", "");
    }

    @NonNull
    @Override
    public VisitorViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_visitor_request, parent, false);
        return new VisitorViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull VisitorViewHolder holder, int position) {
        VisitorRequest visitor = visitorList.get(position);
        // Log values during binding
        Log.d("VisitorAdapter", "Name: " + visitor.getName() + ", Phone: " + visitor.getPhone());


        holder.visitorName.setText(visitor.getName());
        holder.visitorPhone.setText(visitor.getPhone());
        holder.purpose.setText(visitor.getPurpose());
        holder.flatNumber.setText("Flat: " + visitor.getFlat());

        Glide.with(holder.itemView.getContext()).load(visitor.getImageUrl()).into(holder.visitorImage);

        holder.approveButton.setOnClickListener(v -> updateRequestStatus(visitor, "approved"));
        holder.rejectButton.setOnClickListener(v -> updateRequestStatus(visitor, "rejected"));
    }

    @Override
    public int getItemCount() {
        return visitorList.size();
    }

    public static class VisitorViewHolder extends RecyclerView.ViewHolder {
        TextView visitorName, visitorPhone, purpose, flatNumber;
        ImageView visitorImage;
        Button approveButton, rejectButton;

        public VisitorViewHolder(@NonNull View itemView) {
            super(itemView);
            visitorName = itemView.findViewById(R.id.visitorName);
            visitorPhone = itemView.findViewById(R.id.visitorPhone);
            purpose = itemView.findViewById(R.id.visitorPurpose);
            flatNumber = itemView.findViewById(R.id.visitorFlat);
            visitorImage = itemView.findViewById(R.id.visitorImage);
            approveButton = itemView.findViewById(R.id.approveButton);
            rejectButton = itemView.findViewById(R.id.rejectButton);
        }
    }

    private void updateRequestStatus(VisitorRequest visitor, String status) {
        if (societyCode.isEmpty()) return;

        DatabaseReference ref = FirebaseDatabase.getInstance().getReference();

        String visitorKey = visitor.getTimestamp();

        // Set status first
        ref.child("societies").child(societyCode).child("visitorRequests").child(visitorKey)
                .child("status").setValue(status)
                .addOnSuccessListener(aVoid -> {
                    if ("approved".equals(status)) {
                        // Move to visitorLogs
                        ref.child("societies").child(societyCode).child("visitorLogs").child(visitorKey)
                                .setValue(visitor)
                                .addOnSuccessListener(aVoid2 -> {
                                    // Remove from visitorRequests
                                    ref.child("societies").child(societyCode).child("visitorRequests").child(visitorKey)
                                            .removeValue()
                                            .addOnSuccessListener(aVoid3 -> {
                                                // Remove from list and notify
                                                visitorList.remove(visitor);
                                                notifyDataSetChanged();

                                                // Toast confirmation
                                                Toast.makeText(context, "Visitor approved and logged.", Toast.LENGTH_SHORT).show();

                                                // Log in logcat
                                                Log.d("VisitorAdapter", "Visitor Approved: " + visitor.getName() + ", " + visitor.getPhone());
                                            });
                                });
                    } else if ("rejected".equals(status)) {
                        // Just update UI for rejected
                        visitorList.remove(visitor);
                        notifyDataSetChanged();
                        Toast.makeText(context, "Visitor rejected.", Toast.LENGTH_SHORT).show();
                        Log.d("VisitorAdapter", "Visitor Rejected: " + visitor.getName() + ", " + visitor.getPhone());
                    }
                });
    }

}

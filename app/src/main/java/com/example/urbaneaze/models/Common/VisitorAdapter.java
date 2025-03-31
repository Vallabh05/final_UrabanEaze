package com.example.urbaneaze.models.Common;

import android.content.Context;
import android.content.SharedPreferences;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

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
        ref.child("societies").child(societyCode).child("visitorRequests").child(visitor.getTimestamp()) // Use timestamp as key
                .child("status").setValue(status);
    }
}

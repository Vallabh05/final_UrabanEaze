package com.example.urbaneaze.models.Common;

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

    private List<VisitorRequestsFragment.VisitorRequest> visitorList;

    public VisitorAdapter(List<VisitorRequestsFragment.VisitorRequest> visitorList) {
        this.visitorList = visitorList;
    }

    @NonNull
    @Override
    public VisitorViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_visitor_request, parent, false);
        return new VisitorViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull VisitorViewHolder holder, int position) {
        VisitorRequestsFragment.VisitorRequest visitor = visitorList.get(position);

        holder.visitorName.setText(visitor.visitorName);
        holder.visitorPhone.setText(visitor.visitorPhone);
        holder.purpose.setText(visitor.purpose);
        holder.flatNumber.setText("Flat: " + visitor.flatNumber);
        Glide.with(holder.itemView.getContext()).load(visitor.imageUrl).into(holder.visitorImage);

        holder.approveButton.setOnClickListener(v -> updateRequestStatus(visitor.requestId, "approved"));
        holder.rejectButton.setOnClickListener(v -> updateRequestStatus(visitor.requestId, "rejected"));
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

    private void updateRequestStatus(String requestId, String status) {
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference();
        ref.child("societies").child("YOUR_SOCIETY_CODE").child("visitor_requests").child(requestId)
                .child("status").setValue(status);
    }
}

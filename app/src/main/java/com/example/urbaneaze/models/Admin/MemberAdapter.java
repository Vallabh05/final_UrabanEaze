package com.example.urbaneaze.models.Admin;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

import com.example.urbaneaze.R;
import com.google.firebase.database.FirebaseDatabase;

import java.util.List;

public class MemberAdapter extends RecyclerView.Adapter<MemberAdapter.MemberViewHolder> {
    private final List<JoinRequest> membersList;
    private final String userRole;
    private final String societyCode;
    private final Context context;

    public MemberAdapter(Context context, List<JoinRequest> membersList, String userRole, String societyCode) {
        this.context = context;
        this.membersList = membersList;
        this.userRole = userRole;
        this.societyCode = societyCode;
    }

    @NonNull
    @Override
    public MemberViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_member, parent, false);
        return new MemberViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MemberViewHolder holder, int position) {
        JoinRequest member = membersList.get(position);
        holder.memberName.setText(member.getUserName());
        holder.memberRole.setText(member.getRole());

        String flat = member.getFlatNumber();
        if (flat == null || flat.isEmpty() || "Watchman".equalsIgnoreCase(flat)) {
            holder.memberFlatNumber.setVisibility(View.GONE);
        } else {
            holder.memberFlatNumber.setVisibility(View.VISIBLE);
            holder.memberFlatNumber.setText("Flat: " + flat);
        }

        // Show delete button only if current user is admin
        if ("admin".equalsIgnoreCase(userRole)) {
            holder.removeButton.setVisibility(View.VISIBLE);
            holder.removeButton.setOnClickListener(v -> {
                new AlertDialog.Builder(context)
                        .setTitle("Remove Member")
                        .setMessage("Are you sure you want to remove " + member.getUserName() + " from the society?")
                        .setPositiveButton("Yes", (dialog, which) -> {
                            removeUserFromSociety(member.getUserId());
                        })
                        .setNegativeButton("Cancel", null)
                        .show();
            });
        } else {
            holder.removeButton.setVisibility(View.GONE);
        }
    }

    private void removeUserFromSociety(String userId) {
        FirebaseDatabase.getInstance()
                .getReference("societies")
                .child(societyCode)
                .child("members")
                .child(userId)
                .removeValue()
                .addOnSuccessListener(aVoid -> {
                    FirebaseDatabase.getInstance()
                            .getReference("Users")
                            .child(userId)
                            .child("societyCode")
                            .removeValue();
                    Toast.makeText(context, "Member removed successfully", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(context, "Failed to remove member", Toast.LENGTH_SHORT).show();
                });
    }

    @Override
    public int getItemCount() {
        return membersList.size();
    }

    public static class MemberViewHolder extends RecyclerView.ViewHolder {
        TextView memberName, memberRole, memberFlatNumber;
        Button removeButton;

        public MemberViewHolder(@NonNull View itemView) {
            super(itemView);
            memberName = itemView.findViewById(R.id.member_name);
            memberRole = itemView.findViewById(R.id.member_role);
            memberFlatNumber = itemView.findViewById(R.id.member_flat_number);
            removeButton = itemView.findViewById(R.id.btn_remove_member);
        }
    }
}

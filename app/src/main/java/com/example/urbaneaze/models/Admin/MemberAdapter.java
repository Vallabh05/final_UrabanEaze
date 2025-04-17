package com.example.urbaneaze.models.Admin;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.urbaneaze.R;

import java.util.List;

public class MemberAdapter extends RecyclerView.Adapter<MemberAdapter.MemberViewHolder> {
    private final List<JoinRequest> membersList;

    public MemberAdapter(List<JoinRequest> membersList) {
        this.membersList = membersList;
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
    }




    @Override
    public int getItemCount() {
        return membersList.size();
    }

    public static class MemberViewHolder extends RecyclerView.ViewHolder {
        TextView memberName, memberRole, memberFlatNumber;

        public MemberViewHolder(@NonNull View itemView) {
            super(itemView);
            memberName = itemView.findViewById(R.id.member_name);
            memberRole = itemView.findViewById(R.id.member_role);
            memberFlatNumber = itemView.findViewById(R.id.member_flat_number); // Ensure this ID exists in your XML layout
        }
    }
}

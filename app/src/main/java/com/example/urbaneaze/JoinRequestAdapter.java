package com.example.urbaneaze;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class JoinRequestAdapter extends RecyclerView.Adapter<JoinRequestAdapter.ViewHolder> {
    private List<JoinRequest> joinRequests;
    private List<JoinRequest> selectedRequests = new ArrayList<>();

    public JoinRequestAdapter(List<JoinRequest> joinRequests) {
        this.joinRequests = joinRequests;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_join_request, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        JoinRequest request = joinRequests.get(position);

        if (request.getUserName() != null && !request.getUserName().isEmpty()) {
            holder.userNameTextView.setText("User: " + request.getUserName()); // ✅ Show username
        } else {
            holder.userNameTextView.setText("User ID: " + request.getUserId()); // Fallback if username is missing
        }

        holder.selectCheckBox.setOnCheckedChangeListener(null);
        holder.selectCheckBox.setChecked(selectedRequests.contains(request));

        holder.selectCheckBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                selectedRequests.add(request);
            } else {
                selectedRequests.remove(request);
            }
        });
    }



    @Override
    public int getItemCount() {
        return joinRequests.size();
    }

    public List<JoinRequest> getSelectedRequests() {
        return new ArrayList<>(selectedRequests);
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView userNameTextView;
        CheckBox selectCheckBox;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            userNameTextView = itemView.findViewById(R.id.userIdTextView); // Ensure your layout uses userIdTextView for username
            selectCheckBox = itemView.findViewById(R.id.selectCheckBox);
        }
    }
}

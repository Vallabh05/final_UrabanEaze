package com.example.urbaneaze;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class JoinRequestAdapter extends RecyclerView.Adapter<JoinRequestAdapter.ViewHolder> {
    private List<JoinRequest> joinRequests;
    private List<JoinRequest> selectedRequests = new ArrayList<>();
    private Context context;
    private String[] roles = {"member", "watchman", "admin"};

    public JoinRequestAdapter(Context context, List<JoinRequest> joinRequests) {
        this.context = context;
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

        // Display username or fallback to user ID
        if (request.getUserName() != null && !request.getUserName().isEmpty()) {
            holder.userNameTextView.setText("User: " + request.getUserName());
        } else {
            holder.userNameTextView.setText("User ID: " + request.getUserId());
        }

        // Set up the Spinner for role selection
        ArrayAdapter<String> adapter = new ArrayAdapter<>(context, android.R.layout.simple_spinner_item, roles);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        holder.roleSpinner.setAdapter(adapter);

        // Set previously selected role if any
        if (request.getRole() != null) {
            int spinnerPosition = adapter.getPosition(request.getRole());
            holder.roleSpinner.setSelection(spinnerPosition);
        }

        holder.roleSpinner.setOnItemSelectedListener(new SimpleItemSelectedListener() {
            @Override
            public void onItemSelected(int position) {
                request.setRole(roles[position]);
            }
        });

        // Set checkbox state and listener
        holder.selectCheckBox.setOnCheckedChangeListener(null);
        holder.selectCheckBox.setChecked(selectedRequests.contains(request));

        holder.selectCheckBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                if (!selectedRequests.contains(request)) {
                    selectedRequests.add(request);
                }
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
        Spinner roleSpinner;
        CheckBox selectCheckBox;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            userNameTextView = itemView.findViewById(R.id.userIdTextView);
            roleSpinner = itemView.findViewById(R.id.roleSpinner);
            selectCheckBox = itemView.findViewById(R.id.selectCheckBox);
        }
    }

    // Simplified listener to avoid boilerplate
    private abstract static class SimpleItemSelectedListener implements android.widget.AdapterView.OnItemSelectedListener {
        public abstract void onItemSelected(int position);

        @Override
        public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
            onItemSelected(position);
        }

        @Override
        public void onNothingSelected(android.widget.AdapterView<?> parent) {
        }
    }
}

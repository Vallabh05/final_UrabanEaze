package com.example.urbaneaze.models.Admin;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.urbaneaze.R;

import java.util.ArrayList;
import java.util.List;

public class JoinRequestAdapter extends RecyclerView.Adapter<JoinRequestAdapter.ViewHolder> {
    private List<JoinRequest> joinRequests;
    private List<JoinRequest> selectedRequests = new ArrayList<>();
    private final String[] roles = {"member", "watchman", "admin"};

    // ✅ FIX: Constructor accepting List<JoinRequest>
    public JoinRequestAdapter(List<JoinRequest> joinRequests) {
        this.joinRequests = joinRequests != null ? joinRequests : new ArrayList<>();
    }

    public void setData(List<JoinRequest> newRequests, String loggedInSocietyCode, String loggedInFlatNumber) {
        joinRequests.clear();
        for (JoinRequest request : newRequests) {
            if (request.getSocietyCode() != null && request.getSocietyCode().equals(loggedInSocietyCode) &&
                    request.getFlatNumber() != null && request.getFlatNumber().equals(loggedInFlatNumber)) {
                joinRequests.add(request);
            }
        }
        notifyDataSetChanged(); // Refresh the list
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

        // Display user name or fallback to user ID
        holder.userNameTextView.setText(request.getUserName() != null ? request.getUserName() : "User: " + request.getUserId());
        holder.flatNumberTextView.setText("Flat No: " + (request.getFlatNumber() != null ? request.getFlatNumber() : "N/A"));

        // Setup role selection spinner
        ArrayAdapter<String> adapter = new ArrayAdapter<>(holder.itemView.getContext(), android.R.layout.simple_spinner_item, roles);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        holder.roleSpinner.setAdapter(adapter);

        if (request.getRole() != null) {
            holder.roleSpinner.setSelection(adapter.getPosition(request.getRole()));
        }

        holder.roleSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                request.setRole(roles[position]);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        // Handle checkbox selection properly
        holder.selectCheckBox.setOnCheckedChangeListener(null); // Reset listener before setting state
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
        TextView userNameTextView, flatNumberTextView;
        Spinner roleSpinner;
        CheckBox selectCheckBox;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            userNameTextView = itemView.findViewById(R.id.userNameTextView);
            flatNumberTextView = itemView.findViewById(R.id.flatNumberTextView);
            roleSpinner = itemView.findViewById(R.id.roleSpinner);
            selectCheckBox = itemView.findViewById(R.id.selectCheckBox);
        }
    }
}

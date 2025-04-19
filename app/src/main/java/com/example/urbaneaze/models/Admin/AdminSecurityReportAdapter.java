package com.example.urbaneaze.models.Admin;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.urbaneaze.R;
import com.example.urbaneaze.models.Watchman.SecurityReport;

import java.util.List;

public class AdminSecurityReportAdapter extends RecyclerView.Adapter<AdminSecurityReportAdapter.ViewHolder> {

    private final List<SecurityReport> reportList;

    public AdminSecurityReportAdapter(List<SecurityReport> reportList) {
        this.reportList = reportList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_security_report_admin, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        SecurityReport report = reportList.get(position);

        // Safety checks
        if (report != null) {
            holder.reportTitle.setText(report.getTitle() != null ? report.getTitle() : "No Title");
            holder.reportDescription.setText(report.getDescription() != null ? report.getDescription() : "No Description");
            holder.reportTimestamp.setText(report.getDate() != null ? report.getDate() : "No Date");
        } else {
            Log.e("Adapter", "Null report object at position: " + position);
        }
    }

    @Override
    public int getItemCount() {
        return reportList != null ? reportList.size() : 0;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView reportTitle, reportDescription, reportTimestamp;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            reportTitle = itemView.findViewById(R.id.reportTitle);
            reportDescription = itemView.findViewById(R.id.reportDescription);
            reportTimestamp = itemView.findViewById(R.id.reportTimestamp);

            if (reportTitle == null || reportDescription == null || reportTimestamp == null) {
                Log.e("ViewHolder", "One or more TextViews are NULL in item_security_report layout");
            }
        }
    }
}

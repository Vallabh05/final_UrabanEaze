package com.example.urbaneaze.models.Common;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.urbaneaze.R;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class VisitorLogAdapter extends RecyclerView.Adapter<VisitorLogAdapter.VisitorLogViewHolder> {

    private final List<VisitorRequest> visitorLogs;
    private final Context context;

    public VisitorLogAdapter(Context context, List<VisitorRequest> visitorLogs) {
        this.context = context;
        this.visitorLogs = visitorLogs;
    }

    @NonNull
    @Override
    public VisitorLogViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_visitor_log, parent, false);
        return new VisitorLogViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull VisitorLogViewHolder holder, int position) {
        VisitorRequest visitor = visitorLogs.get(position);

        holder.visitorName.setText(visitor.getName());
        holder.visitorPurpose.setText("Purpose: " + visitor.getPurpose());
        holder.status.setText("Status: " + visitor.getStatus());

        String formattedTime = formatTimestamp(visitor.getTimestamp());
        holder.dateTime.setText(formattedTime);

        Glide.with(context)
                .load(visitor.getImageUrl())
                .placeholder(R.drawable.placeholder_user) // fallback image
                .into(holder.visitorImage);
    }

    @Override
    public int getItemCount() {
        return visitorLogs.size();
    }

    static class VisitorLogViewHolder extends RecyclerView.ViewHolder {
        TextView visitorName, visitorPurpose, status, dateTime;
        ImageView visitorImage;

        public VisitorLogViewHolder(@NonNull View itemView) {
            super(itemView);
            visitorName = itemView.findViewById(R.id.logVisitorName);
            visitorPurpose = itemView.findViewById(R.id.logPurpose);
            status = itemView.findViewById(R.id.logStatus);
            dateTime = itemView.findViewById(R.id.logDateTime);
            visitorImage = itemView.findViewById(R.id.logVisitorImage);
        }
    }

    private String formatTimestamp(String timestamp) {
        try {
            SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
            Date date = inputFormat.parse(timestamp);
            SimpleDateFormat outputFormat = new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault());
            return outputFormat.format(date);
        } catch (Exception e) {
            e.printStackTrace();
            return "Invalid date";
        }
    }


}

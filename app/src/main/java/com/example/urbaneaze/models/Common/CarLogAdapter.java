package com.example.urbaneaze.models.Common;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.urbaneaze.R;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class CarLogAdapter extends RecyclerView.Adapter<CarLogAdapter.ViewHolder> {
    private List<CarLogModel> carLogs;

    public CarLogAdapter(List<CarLogModel> carLogs) {
        this.carLogs = carLogs;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvCarNumber, tvOwner, tvTimestamp;

        public ViewHolder(View itemView) {
            super(itemView);
            tvCarNumber = itemView.findViewById(R.id.tvCarNumber);
            tvTimestamp = itemView.findViewById(R.id.tvTimestamp);
            tvOwner = itemView.findViewById(R.id.tvOwner);
        }
    }

    @NonNull
    @Override
    public CarLogAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_car_log, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CarLogAdapter.ViewHolder holder, int position) {
        CarLogModel log = carLogs.get(position);
        holder.tvCarNumber.setText("Car: " + log.getCarNumber());
        holder.tvOwner.setText("Owner : " +log.getOwnerName());
        holder.tvTimestamp.setText(formatTimestamp(log.getTimestamp()));
    }

    @Override
    public int getItemCount() {
        return carLogs.size();
    }

    private String formatTimestamp(String timestamp) {
        try {
            long timeMillis = Long.parseLong(timestamp);
            SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault());
            Date resultDate = new Date(timeMillis);
            return sdf.format(resultDate);
        } catch (Exception e) {
            return "Invalid date";
        }
    }

}

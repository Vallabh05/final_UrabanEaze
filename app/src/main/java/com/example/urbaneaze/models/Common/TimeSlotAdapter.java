package com.example.urbaneaze.models.Common;

import android.content.Context;
import android.graphics.Color;
import android.view.*;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.urbaneaze.R;

import java.util.ArrayList;
import java.util.List;

public class TimeSlotAdapter extends RecyclerView.Adapter<TimeSlotAdapter.ViewHolder> {

    private final Context context;
    private final List<String> timeSlots;
    private List<String> selectedSlots = new ArrayList<>();
    private List<String> bookedSlots = new ArrayList<>();
    private final OnSlotClickListener listener;

    public interface OnSlotClickListener {
        void onSlotClick(String slot);
    }

    public TimeSlotAdapter(Context context,
                           List<String> timeSlots,
                           OnSlotClickListener listener) {
        this.context = context;
        this.timeSlots = timeSlots != null ? timeSlots : new ArrayList<>();
        this.listener = listener;
    }

    public void setDisabledSlots(List<String> newBooked) {
        bookedSlots = newBooked != null ? new ArrayList<>(newBooked) : new ArrayList<>();
        notifyDataSetChanged();
    }

    public void setSelectedSlots(List<String> newSelected) {
        selectedSlots = newSelected != null ? new ArrayList<>(newSelected) : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_slot, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        String slot = timeSlots.get(position);
        holder.timeText.setText(slot);

        boolean isBooked = bookedSlots.contains(slot);
        boolean isSelected = selectedSlots.contains(slot);

        if (isBooked) {
            holder.itemView.setEnabled(false);
            holder.itemView.setAlpha(0.5f);
            holder.timeText.setBackgroundResource(R.drawable.bg_slot_booked);
            holder.timeText.setTextColor(Color.DKGRAY);
            holder.itemView.setOnClickListener(null);
        } else {
            holder.itemView.setEnabled(true);
            holder.itemView.setAlpha(1f);

            if (isSelected) {
                holder.timeText.setBackgroundResource(R.drawable.bg_slot_selected);
                holder.timeText.setTextColor(Color.WHITE);
            } else {
                holder.timeText.setBackgroundResource(R.drawable.bg_slot_available);
                holder.timeText.setTextColor(Color.BLACK);
            }

            holder.itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onSlotClick(slot);
                }
            });
        }
    }

    @Override
    public int getItemCount() {
        return timeSlots != null ? timeSlots.size() : 0;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView timeText;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            timeText = itemView.findViewById(R.id.timeSlotText);
        }
    }
}

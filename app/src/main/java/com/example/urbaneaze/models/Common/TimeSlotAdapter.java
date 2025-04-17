package com.example.urbaneaze.models.Common;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.urbaneaze.R;

import java.util.List;

public class TimeSlotAdapter extends RecyclerView.Adapter<TimeSlotAdapter.ViewHolder> {

    public interface OnSlotClickListener {
        void onSlotSelected(int startHour, int endHour);
    }

    private final List<TimeSlot> slots;
    private final OnSlotClickListener listener;
    private int selectedPosition = -1;

    public TimeSlotAdapter(List<TimeSlot> slots, OnSlotClickListener listener) {
        this.slots = slots;
        this.listener = listener;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView timeText;
        public ViewHolder(View itemView) {
            super(itemView);
            timeText = itemView.findViewById(R.id.slotText);
        }
    }

    @NonNull
    @Override
    public TimeSlotAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_slot, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TimeSlotAdapter.ViewHolder holder, int position) {
        TimeSlot slot = slots.get(position);
        String text = formatHour(slot.getStartHour()) + " - " + formatHour(slot.getEndHour());
        holder.timeText.setText(text);
        holder.timeText.setEnabled(!slot.isBooked());

        holder.timeText.setBackgroundResource(position == selectedPosition ? R.drawable.selected_slot_bg :
                (slot.isBooked() ? R.drawable.booked_slot_bg : R.drawable.available_slot_bg));

        holder.itemView.setOnClickListener(v -> {
            if (!slot.isBooked()) {
                selectedPosition = position;
                listener.onSlotSelected(slot.getStartHour(), slot.getEndHour());
                notifyDataSetChanged();
            }
        });
    }

    private String formatHour(int hour24) {
        int hour12 = hour24 % 12 == 0 ? 12 : hour24 % 12;
        String ampm = hour24 < 12 ? "AM" : "PM";
        return hour12 + " " + ampm;
    }

    @Override
    public int getItemCount() {
        return slots.size();
    }
}

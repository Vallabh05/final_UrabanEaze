package com.example.urbaneaze.models.Common;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.urbaneaze.R;
import com.google.firebase.auth.FirebaseAuth;

import java.util.List;

public class TimeSlotAdapter extends RecyclerView.Adapter<TimeSlotAdapter.TimeSlotViewHolder> {

    private final List<TimeSlot> timeSlots;
    private final OnSlotSelectedListener listener;
    private final String currentUserId;
    private int selectedPosition = -1;

    public TimeSlotAdapter(List<TimeSlot> timeSlots, OnSlotSelectedListener listener) {
        this.timeSlots = timeSlots;
        this.listener = listener;
        this.currentUserId = FirebaseAuth.getInstance().getUid(); // Get current user ID
    }

    @NonNull
    @Override
    public TimeSlotViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_slot, parent, false);
        return new TimeSlotViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TimeSlotViewHolder holder, int position) {
        TimeSlot slot = timeSlots.get(position);
        String timeRange = formatHour(slot.getStartHour()) + " - " + formatHour(slot.getEndHour());
        holder.timeText.setText(timeRange);

        boolean isMine = slot.isBooked() && currentUserId != null && currentUserId.equals(slot.getUserId());

        if (slot.isBooked()) {
            if (isMine) {
                // Booked by current user — allow selection
                holder.itemView.setEnabled(true);

                if (selectedPosition == position) {
                    holder.itemView.setBackgroundResource(R.drawable.bg_slot_selected);
                    holder.timeText.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), android.R.color.white));
                } else {
                    holder.itemView.setBackgroundResource(R.drawable.bg_slot_mine); // Custom bg for own booking
                    holder.timeText.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), android.R.color.black));
                }

                holder.itemView.setOnClickListener(v -> {
                    int adapterPosition = holder.getAdapterPosition();
                    if (adapterPosition == RecyclerView.NO_POSITION) return;

                    int previousSelected = selectedPosition;
                    selectedPosition = adapterPosition;

                    notifyItemChanged(previousSelected);
                    notifyItemChanged(selectedPosition);

                    TimeSlot selectedSlot = timeSlots.get(adapterPosition);
                    listener.onSlotSelected(selectedSlot.getStartHour(), selectedSlot.getEndHour());
                });
            } else {
                // Booked by others — disable
                holder.itemView.setEnabled(false);
                holder.itemView.setBackgroundResource(R.drawable.bg_slot_booked);
                holder.timeText.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), android.R.color.darker_gray));
            }
        } else {
            // Available
            holder.itemView.setEnabled(true);
            if (selectedPosition == position) {
                holder.itemView.setBackgroundResource(R.drawable.bg_slot_selected);
                holder.timeText.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), android.R.color.white));
            } else {
                holder.itemView.setBackgroundResource(R.drawable.bg_slot_available);
                holder.timeText.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), android.R.color.black));
            }

            holder.itemView.setOnClickListener(v -> {
                int adapterPosition = holder.getAdapterPosition();
                if (adapterPosition == RecyclerView.NO_POSITION) return;

                int previousSelected = selectedPosition;
                selectedPosition = adapterPosition;

                notifyItemChanged(previousSelected);
                notifyItemChanged(selectedPosition);

                TimeSlot selectedSlot = timeSlots.get(adapterPosition);
                listener.onSlotSelected(selectedSlot.getStartHour(), selectedSlot.getEndHour());
            });
        }
    }

    @Override
    public int getItemCount() {
        return timeSlots.size();
    }

    static class TimeSlotViewHolder extends RecyclerView.ViewHolder {
        TextView timeText;

        public TimeSlotViewHolder(@NonNull View itemView) {
            super(itemView);
            timeText = itemView.findViewById(R.id.tvSlotTime);
        }
    }

    public interface OnSlotSelectedListener {
        void onSlotSelected(int startHour, int endHour);
    }

    // Helper: Format hour to AM/PM
    private String formatHour(int hour) {
        if (hour == 0) return "12 AM";
        if (hour == 12) return "12 PM";
        if (hour < 12) return hour + " AM";
        return (hour - 12) + " PM";
    }
}

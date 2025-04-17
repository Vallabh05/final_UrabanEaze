package com.example.urbaneaze.models.Common;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.urbaneaze.R;

import java.util.List;

public class OwnerBookingAdapter extends RecyclerView.Adapter<OwnerBookingAdapter.ViewHolder> {
    private final List<FacilityBooking> bookings;
    private final OnCancelClickListener cancelClickListener;

    public interface OnCancelClickListener {
        void onCancel(FacilityBooking booking);
    }

    public OwnerBookingAdapter(List<FacilityBooking> bookings, OnCancelClickListener listener) {
        this.bookings = bookings;
        this.cancelClickListener = listener;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtBookingDetails;
        Button btnCancel;

        ViewHolder(View itemView) {
            super(itemView);
            txtBookingDetails = itemView.findViewById(R.id.txtBookingDetails);
            btnCancel = itemView.findViewById(R.id.btnCancelBookingItem);
        }
    }

    @NonNull
    @Override
    public OwnerBookingAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_owner_booking, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OwnerBookingAdapter.ViewHolder holder, int position) {
        FacilityBooking booking = bookings.get(position);
        holder.txtBookingDetails.setText(booking.getAmenity() + " on " + booking.getDate()
                + " from " + booking.getStartTime() + ":00 to " + booking.getEndTime() + ":00");

        holder.btnCancel.setOnClickListener(v -> cancelClickListener.onCancel(booking));
    }

    @Override
    public int getItemCount() {
        return bookings.size();
    }
}

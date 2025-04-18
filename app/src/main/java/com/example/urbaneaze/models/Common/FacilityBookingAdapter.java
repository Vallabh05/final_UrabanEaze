package com.example.urbaneaze.models.Common;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.urbaneaze.R;
import com.google.firebase.auth.FirebaseAuth;

import java.util.ArrayList;
import java.util.List;

public class FacilityBookingAdapter extends RecyclerView.Adapter<FacilityBookingAdapter.ViewHolder> {

    private final Context context;
    private List<FacilityBooking> bookingList;
    private final String currentUserId;
    private final OnCancelRequestListener cancelListener;

    public interface OnCancelRequestListener {
        void onCancelRequested(FacilityBooking booking);
    }

    public FacilityBookingAdapter(Context context, List<FacilityBooking> bookingList, OnCancelRequestListener listener) {
        this.context = context;
        this.bookingList = bookingList != null ? bookingList : new ArrayList<>();
        this.cancelListener = listener;
        this.currentUserId = FirebaseAuth.getInstance().getUid();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_facility_booking, parent, false);
        return new ViewHolder(view);
    }

    @SuppressLint("SetTextI18n")
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        FacilityBooking booking = bookingList.get(position);

        holder.txtBookedBy.setText("User: " + safe(booking.getUserName()));
        holder.txtBookingDate.setText("Date: " + safe(booking.getDate()));
        holder.txtBookingTime.setText("Time: " + formatTime(booking.getStartTime(), booking.getEndTime()));
        holder.txtBookedAmenities.setText("Amenity: " + safe(booking.getAmenity()));

        if (cancelListener != null && booking.getUserId() != null && booking.getUserId().equals(currentUserId)) {
            holder.btnCancel.setVisibility(View.VISIBLE);
            holder.btnCancel.setOnClickListener(v -> cancelListener.onCancelRequested(booking));
        } else {
            holder.btnCancel.setVisibility(View.GONE);
        }

        // Disable click on card itself
        holder.itemView.setOnClickListener(null);
        holder.itemView.setEnabled(false);
        holder.itemView.setAlpha(1f);
    }

    @Override
    public int getItemCount() {
        return bookingList != null ? bookingList.size() : 0;
    }

    public void setData(List<FacilityBooking> newBookings) {
        this.bookingList = newBookings != null ? newBookings : new ArrayList<>();
        notifyDataSetChanged();
    }

    private String safe(String value) {
        return value != null ? value : "N/A";
    }

    private String formatTime(int start, int end) {
        return String.format("%02d:00 - %02d:00", start, end);
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtBookedBy, txtBookingDate, txtBookingTime, txtBookedAmenities;
        Button btnCancel;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtBookedBy = itemView.findViewById(R.id.txtBookedBy);
            txtBookingDate = itemView.findViewById(R.id.txtBookedDate);
            txtBookingTime = itemView.findViewById(R.id.txtBookedTimeSlot);
            txtBookedAmenities = itemView.findViewById(R.id.txtBookedAmenities);
            btnCancel = itemView.findViewById(R.id.btnCancelBooking);
        }
    }
}

package com.example.urbaneaze.models.Common;

import android.annotation.SuppressLint;
import android.content.Context;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.urbaneaze.R;

import java.util.ArrayList;
import java.util.List;

public class FacilityBookingAdapter extends RecyclerView.Adapter<FacilityBookingAdapter.ViewHolder> {

    private final Context context;
    private List<FacilityBooking> bookingList;

    public FacilityBookingAdapter(Context context, List<FacilityBooking> bookingList) {
        this.context = context;
        this.bookingList = bookingList != null ? bookingList : new ArrayList<>();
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
        holder.txtBookingDate.setText("Date: " + safe(booking.getSelectedDate()));
        holder.txtBookingTime.setText("Time: " + safe(booking.getSelectedTime()));

        List<String> amenities = booking.getSelectedAmenities();
        if (amenities != null && !amenities.isEmpty()) {
            holder.txtBookedAmenities.setText("Amenities: " + TextUtils.join(", ", amenities));
        } else {
            holder.txtBookedAmenities.setText("Amenities: None");
        }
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

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtBookedBy, txtBookingDate, txtBookingTime, txtBookedAmenities;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtBookedBy = itemView.findViewById(R.id.txtBookedBy);
            txtBookingDate = itemView.findViewById(R.id.txtBookedDate);
            txtBookingTime = itemView.findViewById(R.id.txtBookedTimeSlot);
            txtBookedAmenities = itemView.findViewById(R.id.txtBookedAmenities);
        }
    }
}

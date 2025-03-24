package com.example.urbaneaze.models.Common;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.urbaneaze.R;
import com.example.urbaneaze.models.FacilityBooking;

import java.util.ArrayList;
import java.util.List;

public class FacilityBookingAdapter extends RecyclerView.Adapter<FacilityBookingAdapter.ViewHolder> {
    private Context context;
    private List<FacilityBooking> bookingList;

    public FacilityBookingAdapter(Context context, List<FacilityBooking> bookingList) {
        this.context = context;
        // Ensure bookingList is never null to prevent NullPointerExceptions
        this.bookingList = bookingList != null ? bookingList : new ArrayList<>();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_facility_booking, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        FacilityBooking booking = bookingList.get(position);

        holder.txtBookedBy.setText("User: " + (booking.getUserName() != null ? booking.getUserName() : "N/A"));
        holder.txtBookingDate.setText("Date: " + (booking.getSelectedDate() != null ? booking.getSelectedDate() : "N/A"));
        holder.txtBookingTime.setText("Time: " + (booking.getSelectedTime() != null ? booking.getSelectedTime() : "N/A"));

        List<String> amenities = booking.getSelectedAmenities();
        if (amenities != null && !amenities.isEmpty()) {
            holder.txtBookedAmenities.setText("Amenities: " + String.join(", ", amenities));
        } else {
            holder.txtBookedAmenities.setText("Amenities: None");
        }
    }

    @Override
    public int getItemCount() {
        return bookingList != null ? bookingList.size() : 0;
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

package com.example.urbaneaze;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.urbaneaze.models.FacilityBooking;

import java.util.List;

public class FacilityBookingAdapter extends RecyclerView.Adapter<FacilityBookingAdapter.ViewHolder> {
    private Context context;
    private List<FacilityBooking> bookingList;

    public FacilityBookingAdapter(Context context, List<FacilityBooking> bookingList) {
        this.context = context;
        this.bookingList = bookingList;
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
        holder.txtBookedBy.setText("User: " + booking.getUserName());
        holder.txtBookingDate.setText("Date: " + booking.getSelectedDate());
        holder.txtBookingTime.setText("Time: " + booking.getSelectedTime());
        holder.txtBookedAmenities.setText("Amenities: " + String.join(", ", booking.getSelectedAmenities()));
    }

    @Override
    public int getItemCount() {
        return bookingList.size();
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

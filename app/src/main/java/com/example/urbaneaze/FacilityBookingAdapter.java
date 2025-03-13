package com.example.urbaneaze;

import com.example.urbaneaze.models.FacilityBooking;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class FacilityBookingAdapter extends RecyclerView.Adapter<FacilityBookingAdapter.ViewHolder> {
    private List<FacilityBooking> bookingList;

    public FacilityBookingAdapter(List<FacilityBooking> bookingList) {
        this.bookingList = (bookingList != null) ? bookingList : new ArrayList<>();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_facility_booking, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        FacilityBooking booking = bookingList.get(position);

        if (booking != null) {
            StringBuilder amenities = new StringBuilder();
            List<String> amenitiesList = booking.getSelectedAmenities();

            if (amenitiesList != null && !amenitiesList.isEmpty()) {
                for (String amenity : amenitiesList) {
                    amenities.append(amenity).append(", ");
                }
                // Remove the trailing comma and space
                amenities.setLength(amenities.length() - 2);
            } else {
                amenities.append("Unknown Facility");
            }

            holder.bookingInfo.setText(String.format(
                    "Facility: %s\nBooked By: %s\nDate: %s\nTime: %s",
                    amenities.toString(),
                    booking.getUserName() != null ? booking.getUserName() : "Unknown User",
                    booking.getSelectedDate() != null ? booking.getSelectedDate() : "Unknown Date",
                    booking.getSelectedTime() != null ? booking.getSelectedTime() : "Unknown Time"
            ));
        }
    }



    @Override
    public int getItemCount() {
        return bookingList.size();
    }

    // Efficiently update bookings
    public void updateBookings(List<FacilityBooking> newBookings) {
        bookingList.clear();
        if (newBookings != null) {
            bookingList.addAll(newBookings);
        }
        notifyDataSetChanged();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView bookingInfo;

        public ViewHolder(View itemView) {
            super(itemView);
            bookingInfo = itemView.findViewById(R.id.bookingInfo);
        }
    }
}

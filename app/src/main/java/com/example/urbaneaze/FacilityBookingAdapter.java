package com.example.urbaneaze;
import com.example.urbaneaze.models.FacilityBooking;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class FacilityBookingAdapter extends RecyclerView.Adapter<FacilityBookingAdapter.ViewHolder> {
    private List<FacilityBooking> bookingList;

    public FacilityBookingAdapter(List<FacilityBooking> bookingList) {
        this.bookingList = bookingList;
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
        holder.bookingInfo.setText("Facility: " + booking.getFacilityName() + "\nBooked By: " + booking.getUserName() + "\nDate: " + booking.getDate() + " Time: " + booking.getTime());
    }

    @Override
    public int getItemCount() {
        return bookingList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView bookingInfo;

        public ViewHolder(View itemView) {
            super(itemView);
            bookingInfo = itemView.findViewById(R.id.bookingInfo);
        }
    }
}

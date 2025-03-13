package com.example.urbaneaze;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class AmenitiesAdapter extends RecyclerView.Adapter<AmenitiesAdapter.ViewHolder> {

    private List<String> amenitiesList;
    private OnAmenityClickListener amenityClickListener;

    // Interface for click handling
    public interface OnAmenityClickListener {
        void onAmenityClick(String amenity);
    }

    // Constructor
    public AmenitiesAdapter(List<String> amenitiesList, OnAmenityClickListener listener) {
        this.amenitiesList = amenitiesList;
        this.amenityClickListener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_amenity, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        String amenity = amenitiesList.get(position);
        holder.txtAmenity.setText(amenity);

        // Handle item click
        holder.itemView.setOnClickListener(v -> amenityClickListener.onAmenityClick(amenity));
    }

    @Override
    public int getItemCount() {
        return (amenitiesList != null) ? amenitiesList.size() : 0;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtAmenity;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtAmenity = itemView.findViewById(R.id.txtAmenity);
        }
    }
}

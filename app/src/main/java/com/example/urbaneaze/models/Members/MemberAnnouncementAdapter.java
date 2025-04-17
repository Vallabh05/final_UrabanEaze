package com.example.urbaneaze.models.Members;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.urbaneaze.R;

import java.util.ArrayList;

public class MemberAnnouncementAdapter extends RecyclerView.Adapter<MemberAnnouncementAdapter.ViewHolder> {

    private ArrayList<MemberAnnouncementModel> list;
    private Context context;

    public MemberAnnouncementAdapter(ArrayList<MemberAnnouncementModel> list, Context context) {
        this.list = list;
        this.context = context;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView announcementText;
        TextView timestampText;  // Added TextView for timestamp
        ImageView announcementImage;
        ImageButton pdfButton;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            announcementText = itemView.findViewById(R.id.announcementText);
            timestampText = itemView.findViewById(R.id.timestampText);  // Initialize timestamp TextView
            announcementImage = itemView.findViewById(R.id.announcementImage);
            pdfButton = itemView.findViewById(R.id.pdfButton);
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.announcement_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        MemberAnnouncementModel model = list.get(position);

        // Set the announcement text
        holder.announcementText.setText(model.getText() != null ? model.getText() : "No description");

        // Set the timestamp text
        String timestamp = model.getTimestamp();  // Get the timestamp
        holder.timestampText.setText(timestamp != null ? timestamp : "No timestamp available"); // Display timestamp

        String fileUrl = model.getFileUrl();

        if (fileUrl != null && !fileUrl.isEmpty()) {
            // If we manually know a certain URL is a PDF, use contains keyword
            boolean isPdf = fileUrl.contains("/Announcements/") && model.getText().toLowerCase().contains("pdf");

            if (isPdf) {
                holder.announcementImage.setVisibility(View.GONE);
                holder.pdfButton.setVisibility(View.VISIBLE);
                holder.pdfButton.setOnClickListener(v -> {
                    Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(fileUrl));
                    context.startActivity(intent);
                });
            } else {
                holder.pdfButton.setVisibility(View.GONE);
                holder.announcementImage.setVisibility(View.VISIBLE);
                Glide.with(context)
                        .load(fileUrl)
                        .placeholder(R.drawable.ic_file_placeholder)
                        .into(holder.announcementImage);
            }
        } else {
            holder.announcementImage.setVisibility(View.GONE);
            holder.pdfButton.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return list.size();
    }
}

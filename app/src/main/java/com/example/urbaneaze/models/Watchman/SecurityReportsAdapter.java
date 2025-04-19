package com.example.urbaneaze.models.Watchman;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import android.widget.ArrayAdapter;

import com.example.urbaneaze.R;

import java.util.ArrayList;

public class SecurityReportsAdapter extends ArrayAdapter<SecurityReport> {
    private EditText reportTitle;


    public SecurityReportsAdapter(Context context, ArrayList<SecurityReport> reports) {
        super(context, 0, reports);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_security_report, parent, false);
        }

        SecurityReport report = getItem(position);

        TextView title = convertView.findViewById(R.id.reportTitle);
        TextView description = convertView.findViewById(R.id.reportDescription);
        TextView date = convertView.findViewById(R.id.reportDate);

        if (report != null) {
            title.setText(report.getTitle());
            description.setText(report.getDescription());
            date.setText(report.getDate());
        }

        return convertView;
    }
}

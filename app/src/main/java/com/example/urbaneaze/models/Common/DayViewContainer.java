package com.example.urbaneaze.models.Common;

import android.view.View;
import android.widget.TextView;
import com.example.urbaneaze.R;  // Ensure this matches your package
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.kizitonwose.calendar.view.*;

public class DayViewContainer extends ViewContainer {
    public final TextView textView;
    public final View view;

    public DayViewContainer(@NonNull View view) {
        super(view);
        this.view = view;
        this.textView = view.findViewById(R.id.calendarDayText);
    }
}

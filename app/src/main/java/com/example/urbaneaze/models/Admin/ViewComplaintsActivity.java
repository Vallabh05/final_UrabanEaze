package com.example.urbaneaze.models.Admin;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.urbaneaze.R;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

/**
 * BUG-13 fix: ViewComplaintsActivity was a stub (325 bytes).
 * Now fetches complaints from Firebase and displays them read-only.
 */
public class ViewComplaintsActivity extends AppCompatActivity {

    private static final String TAG = "ViewComplaints";

    private RecyclerView complaintsRecyclerView;
    private TextView emptyComplaintsText;
    private final List<ComplaintItem> complaints = new ArrayList<>();
    private ComplaintsAdapter adapter;
    private DatabaseReference complaintsRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_complaints);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        complaintsRecyclerView = findViewById(R.id.complaintsRecyclerView);
        emptyComplaintsText = findViewById(R.id.emptyComplaintsText);

        complaintsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ComplaintsAdapter(complaints);
        complaintsRecyclerView.setAdapter(adapter);

        SharedPreferences prefs = getSharedPreferences("UserSession", MODE_PRIVATE);
        String societyCode = prefs.getString("societyCode", "");

        if (societyCode.isEmpty()) {
            Toast.makeText(this, "Society code not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        complaintsRef = FirebaseDatabase.getInstance().getReference()
                .child("societies").child(societyCode).child("complains");

        loadComplaints();
    }

    private void loadComplaints() {
        complaintsRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                complaints.clear();
                for (DataSnapshot snap : snapshot.getChildren()) {
                    ComplaintItem item = new ComplaintItem(
                            snap.child("name").getValue(String.class),
                            snap.child("flatNumber").getValue(String.class),
                            snap.child("title").getValue(String.class),
                            snap.child("message").getValue(String.class),
                            snap.child("timestamp").getValue(String.class)
                    );
                    complaints.add(0, item); // newest first
                }
                adapter.notifyDataSetChanged();
                emptyComplaintsText.setVisibility(complaints.isEmpty() ? View.VISIBLE : View.GONE);
                complaintsRecyclerView.setVisibility(complaints.isEmpty() ? View.GONE : View.VISIBLE);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "Failed to load complaints", error.toException());
                Toast.makeText(ViewComplaintsActivity.this, "Failed to load complaints", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // ── Inner model ──────────────────────────────────────────────────────────

    private static class ComplaintItem {
        final String name, flatNumber, title, message, timestamp;
        ComplaintItem(String name, String flatNumber, String title, String message, String timestamp) {
            this.name = name != null ? name : "Unknown";
            this.flatNumber = flatNumber != null ? flatNumber : "?";
            this.title = title != null ? title : "";
            this.message = message != null ? message : "";
            this.timestamp = timestamp != null ? timestamp : "";
        }
    }

    // ── Adapter ──────────────────────────────────────────────────────────────

    private static class ComplaintsAdapter extends RecyclerView.Adapter<ComplaintsAdapter.VH> {

        private final List<ComplaintItem> items;
        ComplaintsAdapter(List<ComplaintItem> items) { this.items = items; }

        static class VH extends RecyclerView.ViewHolder {
            TextView tvName, tvFlat, tvTimestamp, tvTitle, tvMessage;
            VH(View v) {
                super(v);
                tvName = v.findViewById(R.id.textViewComplainUsername);
                tvFlat = v.findViewById(R.id.textViewComplainFlat);
                tvTimestamp = v.findViewById(R.id.textViewComplainTimestamp);
                tvTitle = v.findViewById(R.id.textViewComplainTitle);
                tvMessage = v.findViewById(R.id.textViewComplainMessage);
            }
        }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_complaint, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull VH holder, int position) {
            ComplaintItem item = items.get(position);
            holder.tvName.setText(item.name);
            holder.tvFlat.setText(" Flat No: " + item.flatNumber);
            holder.tvTimestamp.setText(item.timestamp);
            holder.tvTitle.setText(item.title);
            holder.tvMessage.setText(item.message);
        }

        @Override
        public int getItemCount() { return items.size(); }
    }
}

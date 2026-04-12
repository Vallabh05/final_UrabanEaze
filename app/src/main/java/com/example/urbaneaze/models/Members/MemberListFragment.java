package com.example.urbaneaze.models.Members;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.urbaneaze.R;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

/**
 * Read-only member list for regular members.
 * Shows all society members (name, flat, role) without admin controls.
 * BUG-04 fix: replaces AdminMembersFragment in MemberDashboardActivity.
 */
public class MemberListFragment extends Fragment {

    private DatabaseReference databaseRef;
    private RecyclerView recyclerView;
    private MembersListAdapter adapter;
    private final List<MemberItem> memberItems = new ArrayList<>();
    private TextView emptyText;
    private ValueEventListener membersListener;
    private DatabaseReference membersRef;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_member_list, container, false);

        recyclerView = view.findViewById(R.id.memberListRecyclerView);
        emptyText = view.findViewById(R.id.emptyMembersText);

        databaseRef = FirebaseDatabase.getInstance().getReference();
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new MembersListAdapter(memberItems);
        recyclerView.setAdapter(adapter);

        loadMembers();
        return view;
    }

    private void loadMembers() {
        SharedPreferences prefs = requireActivity()
                .getSharedPreferences("UserSession", Context.MODE_PRIVATE);
        String societyCode = prefs.getString("societyCode", "");

        if (societyCode.isEmpty()) {
            Toast.makeText(getContext(), "Society code not found", Toast.LENGTH_SHORT).show();
            return;
        }

        membersRef = databaseRef.child("societies").child(societyCode).child("members");
        membersListener = membersRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                memberItems.clear();
                for (DataSnapshot memberSnap : snapshot.getChildren()) {
                    String name = memberSnap.child("username").getValue(String.class);
                    String role = memberSnap.child("role").getValue(String.class);
                    String flat = memberSnap.child("flatNumber").getValue(String.class);
                    memberItems.add(new MemberItem(
                            name != null ? name : "Unknown",
                            role != null ? role : "member",
                            flat != null ? flat : "-"
                    ));
                }
                adapter.notifyDataSetChanged();
                if (emptyText != null) {
                    emptyText.setVisibility(memberItems.isEmpty() ? View.VISIBLE : View.GONE);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(getContext(), "Failed to load members", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        // BUG-18/19 prevention: always remove listeners to avoid memory leaks
        if (membersRef != null && membersListener != null) {
            membersRef.removeEventListener(membersListener);
        }
    }

    // ── Inner model ──────────────────────────────────────────────────────────

    public static class MemberItem {
        final String name, role, flatNumber;
        MemberItem(String name, String role, String flatNumber) {
            this.name = name;
            this.role = role;
            this.flatNumber = flatNumber;
        }
    }

    // ── Inner adapter ────────────────────────────────────────────────────────

    private static class MembersListAdapter
            extends RecyclerView.Adapter<MembersListAdapter.VH> {

        private final List<MemberItem> items;

        MembersListAdapter(List<MemberItem> items) { this.items = items; }

        static class VH extends RecyclerView.ViewHolder {
            TextView tvName, tvRole, tvFlat, tvInitial;
            VH(View v) {
                super(v);
                tvName = v.findViewById(R.id.tvMemberName);
                tvRole = v.findViewById(R.id.tvMemberRole);
                tvFlat = v.findViewById(R.id.tvMemberFlat);
                tvInitial = v.findViewById(R.id.tvMemberInitial);
            }
        }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_member_list, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull VH holder, int position) {
            MemberItem item = items.get(position);
            holder.tvName.setText(item.name);
            holder.tvRole.setText(item.role.substring(0, 1).toUpperCase() + item.role.substring(1));
            holder.tvFlat.setText("Flat: " + item.flatNumber);
            holder.tvInitial.setText(item.name.isEmpty() ? "?" : String.valueOf(item.name.charAt(0)).toUpperCase());
        }

        @Override
        public int getItemCount() { return items.size(); }
    }
}

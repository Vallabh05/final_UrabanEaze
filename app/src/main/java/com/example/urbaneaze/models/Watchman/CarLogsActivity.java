package com.example.urbaneaze.models.Watchman;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.urbaneaze.R;
import com.example.urbaneaze.models.Common.CarLogAdapter;
import com.example.urbaneaze.models.Common.CarLogModel;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class CarLogsActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private CarLogAdapter adapter;
    private List<CarLogModel> carLogList;
    private FirebaseFirestore db;
    private FirebaseAuth auth;
    private String societyName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_car_logs);

        recyclerView = findViewById(R.id.recyclerViewLogs);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        carLogList = new ArrayList<>();
        adapter = new CarLogAdapter(carLogList);
        recyclerView.setAdapter(adapter);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        societyName = getIntent().getStringExtra("societyName");
        loadCarLogs();
    }

    private void loadCarLogs() {
        String uid = auth.getCurrentUser().getUid();
        db.collection("Users").document(uid)
                .get()
                .addOnSuccessListener(userSnapshot -> {
                    if (userSnapshot.exists()) {
                        String carNumber = userSnapshot.getString("carNumber");

                        if (carNumber != null && !carNumber.isEmpty()) {
                            db.collection("CarLogs").document(societyName).collection("Logs")
                                    .whereEqualTo("carNumber", carNumber)
                                    .orderBy("timestamp", Query.Direction.DESCENDING)
                                    .get()
                                    .addOnSuccessListener(queryDocumentSnapshots -> {
                                        carLogList.clear();
                                        for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                                            CarLogModel log = doc.toObject(CarLogModel.class);
                                            carLogList.add(log);
                                        }
                                        adapter.notifyDataSetChanged();
                                    });
                        }
                    }
                });
    }
}

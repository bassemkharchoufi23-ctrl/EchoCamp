package com.example.ecocamp;

import android.content.Intent;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import android.view.MenuItem;

import java.util.List;

public class AdminReservationsActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private AdminReservationAdapter adapter;
    private DatabaseHelper dbHelper;
    private BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_reservations);

        dbHelper = new DatabaseHelper(this);
        recyclerView = findViewById(R.id.recycler_all_reservations);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        List<Reservation> reservations = dbHelper.getAllReservations();
        adapter = new AdminReservationAdapter(this, reservations);
        recyclerView.setAdapter(adapter);

        bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setSelectedItemId(R.id.nav_reservations);

        bottomNavigationView.setOnNavigationItemSelectedListener(new BottomNavigationView.OnNavigationItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                int itemId = item.getItemId();
                if (itemId == R.id.nav_campings) {
                    startActivity(new Intent(getApplicationContext(), DashboardAdminActivity.class));
                    overridePendingTransition(0, 0);
                    return true;
                } else if (itemId == R.id.nav_reservations) {
                    return true;
                } else if (itemId == R.id.nav_album) {
                    Intent intent = new Intent(getApplicationContext(), DashboardAdminActivity.class);
                    intent.putExtra("SCROLL_TO", "ALBUM");
                    startActivity(intent);
                    overridePendingTransition(0, 0);
                    return true;
                } else if (itemId == R.id.nav_dashboard_images) {
                    Intent intent = new Intent(getApplicationContext(), DashboardAdminActivity.class);
                    intent.putExtra("SCROLL_TO", "DASH_IMAGES");
                    startActivity(intent);
                    overridePendingTransition(0, 0);
                    return true;
                }
                return false;
            }
        });
    }






    @Override
    protected void onResume() {
        super.onResume();

        List<Reservation> reservations = dbHelper.getAllReservations();
        adapter = new AdminReservationAdapter(this, reservations);
        recyclerView.setAdapter(adapter);
    }
}

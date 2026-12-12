package com.example.ecocamp;

import androidx.appcompat.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.widget.Button;
import android.widget.ImageView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.os.Bundle;
import android.widget.Toast;
import android.text.TextWatcher;
import android.text.Editable;
import java.util.ArrayList;
import java.util.List;

public class AdminManageActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private AdminCampingAdapter adapter;
    private DatabaseHelper dbHelper;
    private List<CampingSite> allCampingSites; // Liste complète pour la recherche

    // UI from admin dashboard layout
    private ImageView imgProfile, imgBookingIcon, imgAI, imgMapIcon, imgHome;
    private Button btnBooking, btnMap, btnSearch;
    private android.widget.ImageButton btnAddCamping; // New Add Button
    private android.widget.EditText editSearch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        dbHelper = new DatabaseHelper(this);
        recyclerView = findViewById(R.id.admin_recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));


        imgProfile = findViewById(R.id.imgProfile);
        imgBookingIcon = findViewById(R.id.imgBooking);
        imgAI = findViewById(R.id.imgAI);
        imgMapIcon = findViewById(R.id.imgMap);
        imgHome = findViewById(R.id.imgHome);

        editSearch = findViewById(R.id.editSearch);
        btnSearch = findViewById(R.id.btnSearch);

        imgProfile.setOnClickListener(v -> {
            Intent intent = new Intent(this, ProfileActivity.class);
            SharedPreferences prefs = getSharedPreferences("ecocampPrefs", MODE_PRIVATE);
            String email = prefs.getString("userEmail", null);
            if (email != null) {
                intent.putExtra("userEmail", email);
            }
            startActivity(intent);
        });
        imgAI.setOnClickListener(v -> startActivity(new Intent(this, AssistantActivity.class)));
        imgMapIcon.setOnClickListener(v -> startActivity(new Intent(this, MapActivity.class)));
        imgHome.setOnClickListener(v -> startActivity(new Intent(this, DashboardActivity.class)));
        imgBookingIcon.setOnClickListener(v -> startActivity(new Intent(this, BookingActivity.class)));

        btnBooking.setOnClickListener(v -> startActivity(new Intent(this, BookingActivity.class)));
        btnMap.setOnClickListener(v -> startActivity(new Intent(this, MapActivity.class)));


        btnSearch.setOnClickListener(v -> performSearch());
        

        editSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                performSearch();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // 🔹 Add Camping Button Click
        btnAddCamping.setOnClickListener(v -> {
            Intent intent = new Intent(AdminManageActivity.this, AddEditCampingActivity.class);
            startActivity(intent);
        });

        loadCampings();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadCampings();
    }

    private void loadCampings() {
        allCampingSites = dbHelper.getAllCampingSites();
        updateAdapter(allCampingSites);
    }

    private void updateAdapter(List<CampingSite> sites) {
        adapter = new AdminCampingAdapter(this, sites, new AdminCampingAdapter.OnItemClickListener() {
            @Override
            public void onEditClick(CampingSite site) {

                Intent intent = new Intent(AdminManageActivity.this, AddEditCampingActivity.class);
                intent.putExtra(AddEditCampingActivity.EXTRA_ID, site.getId());
                intent.putExtra(AddEditCampingActivity.EXTRA_NAME, site.getName());
                intent.putExtra(AddEditCampingActivity.EXTRA_PRICE, site.getPrice());
                intent.putExtra(AddEditCampingActivity.EXTRA_IMAGE_URI, site.getImageUri());
                intent.putExtra(AddEditCampingActivity.EXTRA_VIDEO_URI, site.getVideoUri());
                intent.putExtra(AddEditCampingActivity.EXTRA_LAT, site.getLatitude());
                intent.putExtra(AddEditCampingActivity.EXTRA_LON, site.getLongitude());
                intent.putExtra(AddEditCampingActivity.EXTRA_DESC, site.getDescription());
                startActivity(intent);
            }
            @Override
            public void onDeleteClick(CampingSite site) {
                new AlertDialog.Builder(AdminManageActivity.this)
                        .setTitle("Supprimer")
                        .setMessage("Voulez-vous supprimer " + site.getName() + " ?")
                        .setPositiveButton("Oui", (dialog, which) -> {
                            boolean deleted = dbHelper.deleteCampingSite(site.getId());
                            if (deleted) {
                                Toast.makeText(AdminManageActivity.this, "Supprimé", Toast.LENGTH_SHORT).show();
                                loadCampings(); // recharge la liste
                            } else {
                                Toast.makeText(AdminManageActivity.this, "Erreur", Toast.LENGTH_SHORT).show();
                            }
                        })
                        .setNegativeButton("Non", null)
                        .show();
            }
        });

        recyclerView.setAdapter(adapter);
    }

    private void performSearch() {
        String query = editSearch.getText().toString().trim().toLowerCase();
        List<CampingSite> filteredList = new ArrayList<>();

        if (allCampingSites == null) return;

        if (query.isEmpty()) {

            filteredList.addAll(allCampingSites);
        } else {

            for (CampingSite site : allCampingSites) {
                if (site.getName().toLowerCase().contains(query)) {
                    filteredList.add(site);
                }
            }
        }


        updateAdapter(filteredList);
    }
}

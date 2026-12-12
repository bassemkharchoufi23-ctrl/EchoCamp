package com.example.ecocamp;

import android.content.Intent;
import android.os.Bundle;
import android.content.SharedPreferences;
import android.widget.Button;
import android.widget.EditText;
import android.text.TextWatcher;
import android.text.Editable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class BookingActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private BookingAdapter adapter;
    private DatabaseHelper databaseHelper;
    private EditText editSearch;
    private Button btnSearch;
    private List<Camping> allCampings; // Liste complète pour la recherche

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking);
        NavigationHelper.setupNavigation(this, R.id.imgBooking);
        // 🔹 Initialisation du RecyclerView et des données de camping
        recyclerView = findViewById(R.id.booking_recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        databaseHelper = new DatabaseHelper(this);
        allCampings = databaseHelper.getAllCampings();

        adapter = new BookingAdapter(this, allCampings, camping -> {
            // Lancer le formulaire de réservation en passant le nom du camping et l'email
            String email = getIntent().getStringExtra("userEmail");
            if (email == null) {
                // Récupérer depuis SharedPreferences
                SharedPreferences prefs = getSharedPreferences("ecocampPrefs", MODE_PRIVATE);
                email = prefs.getString("userEmail", null);
            }
            if (email == null) {
                email = databaseHelper.getUserEmail();
            }

            Intent intent = new Intent(BookingActivity.this, ReservationFormActivity.class);
            intent.putExtra("campName", camping.getName());
            intent.putExtra("date", ""); // laisser vide pour que l'utilisateur choisisse
            if (email != null) {
                intent.putExtra("email", email);
            }
            startActivity(intent);
        });

        recyclerView.setAdapter(adapter);

        // 🔹 Initialisation de la barre de recherche
        initSearchBar();

        // 🔹 Vérifier si une recherche a été passée depuis DashboardActivity
        String searchQuery = getIntent().getStringExtra("searchQuery");
        if (searchQuery != null && !searchQuery.isEmpty()) {
            editSearch.setText(searchQuery);
            performSearch();
        }


    }

    private void initSearchBar() {
        editSearch = findViewById(R.id.editSearch);
        btnSearch = findViewById(R.id.btnSearch);

        // 🔹 Recherche au clic sur le bouton
        btnSearch.setOnClickListener(v -> performSearch());

        // 🔹 Recherche en temps réel pendant la saisie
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
    }

    private void performSearch() {
        String query = editSearch.getText().toString().trim().toLowerCase();
        List<Camping> filteredList = new ArrayList<>();

        if (query.isEmpty()) {
            // Si la recherche est vide, afficher tous les campings
            filteredList.addAll(allCampings);
        } else {
            // Filtrer les campings par nom
            for (Camping camping : allCampings) {
                if (camping.getName().toLowerCase().contains(query)) {
                    filteredList.add(camping);
                }
            }
        }

        // Mettre à jour l'adapter avec la liste filtrée
        adapter.setCampingList(filteredList);
        adapter.notifyDataSetChanged();
    }


    @Override
    protected void onResume() {
        super.onResume();
        // 🔹 تحديث البيانات عند العودة إلى الصفحة
        if (adapter != null) {
            allCampings = databaseHelper.getAllCampings();
            // Réappliquer la recherche si nécessaire
            performSearch();
        }
    }
}
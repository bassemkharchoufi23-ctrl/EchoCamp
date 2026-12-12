package com.example.ecocamp;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.VideoView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.Calendar;
import java.util.List;

public class DashboardActivity extends AppCompatActivity {

    private TextView txtWeather, txtWelcome;
    private EditText editSearch;
    private Button btnSearch;
    private RecyclerView recyclerDashImages;
    private RecyclerView recyclerAlbumMember;
    private DatabaseHelper dbHelper;

    // 🔹 Déclarer les boutons de navigation
    private ImageView imgHome, imgBooking, imgProfile, imgAssistant, imgMap;

    // 🔹 VideoView pour le fond
    private VideoView videoBackground;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        // 🔹 Liaison des vues principales
        txtWeather = findViewById(R.id.txtWeather);
        txtWelcome = findViewById(R.id.txtWelcome);
        recyclerDashImages = findViewById(R.id.recycler_dashboard_member);
        recyclerAlbumMember = findViewById(R.id.recycler_album_member);
        videoBackground = findViewById(R.id.videoBackground);

        // 🔹 Liaison des boutons de navigation
        imgHome = findViewById(R.id.imgHome);
        imgBooking = findViewById(R.id.imgBooking);
        imgProfile = findViewById(R.id.imgProfile);
        imgAssistant = findViewById(R.id.imgAI);
        imgMap = findViewById(R.id.imgMap);

        dbHelper = new DatabaseHelper(this);

        // 🔹 Configurer la navigation
        setupNavigation();

        // 🔹 Initialiser les autres composants
        setupDashboardImages();
        setupAlbum();
        initSearchBar();
        showWelcomeMessage();
        showWeatherByTime();
        playBackgroundVideo();
    }

    // 🔹 Méthode pour jouer la vidéo en boucle
    private void playBackgroundVideo() {
        if (videoBackground == null) return;

        String path = "android.resource://" + getPackageName() + "/" + R.raw.campping;
        videoBackground.setVideoURI(Uri.parse(path));

        videoBackground.setOnPreparedListener(mp -> {
            mp.setLooping(true);   // Boucle infinie
            mp.setVolume(0, 0);    // Vidéo silencieuse
            videoBackground.start();
        });
    }

    // 🔹 MÉTHODE PRINCIPALE POUR LA NAVIGATION
    private void setupNavigation() {
        if (imgHome != null) imgHome.setOnClickListener(v -> openHome());
        if (imgBooking != null) imgBooking.setOnClickListener(v -> openBooking());
        if (imgProfile != null) imgProfile.setOnClickListener(v -> openProfile());
        if (imgAssistant != null) imgAssistant.setOnClickListener(v -> openAssistant());
        if (imgMap != null) imgMap.setOnClickListener(v -> openMap());
    }

    // 🔹 MÉTHODES DE NAVIGATION
    private void openHome() {
        recreate();
    }

    private void openBooking() {
        Intent intent = new Intent(this, BookingActivity.class);
        String email = getSharedPreferences("ecocampPrefs", MODE_PRIVATE)
                .getString("userEmail", null);
        if (email != null) intent.putExtra("userEmail", email);
        startActivity(intent);
    }

    private void openProfile() {
        Intent intent = new Intent(this, ProfileActivity.class);
        String email = getSharedPreferences("ecocampPrefs", MODE_PRIVATE)
                .getString("userEmail", null);
        if (email != null) intent.putExtra("userEmail", email);
        startActivity(intent);
    }

    private void openAssistant() {
        startActivity(new Intent(this, AssistantActivity.class));
    }

    private void openMap() {
        startActivity(new Intent(this, MapActivity.class));
    }

    private void initSearchBar() {
        editSearch = findViewById(R.id.editSearch);
        btnSearch = findViewById(R.id.btnSearch);

        if (btnSearch != null) {
            btnSearch.setOnClickListener(v -> {
                String query = editSearch.getText().toString().trim();
                Intent intent = new Intent(this, BookingActivity.class);
                if (!query.isEmpty()) intent.putExtra("searchQuery", query);
                startActivity(intent);
            });
        }

        if (editSearch != null) {
            editSearch.setOnEditorActionListener((v, actionId, event) -> {
                String query = editSearch.getText().toString().trim();
                Intent intent = new Intent(this, BookingActivity.class);
                if (!query.isEmpty()) intent.putExtra("searchQuery", query);
                startActivity(intent);
                return true;
            });
        }
    }

    private void showWelcomeMessage() {
        String email = getSharedPreferences("ecocampPrefs", MODE_PRIVATE)
                .getString("userEmail", null);

        if (email != null && !email.isEmpty()) {
            String name = extractNameFromEmail(email);
            txtWelcome.setText("Bienvenue " + name);
        } else {
            txtWelcome.setText("Bienvenue à EcoCamp");
        }
    }

    private String extractNameFromEmail(String email) {
        if (email == null || email.isEmpty()) return "";
        String beforeAt = email.split("@")[0];
        String withoutNumbers = beforeAt.replaceAll("[0-9._-]", "");
        if (withoutNumbers.isEmpty()) return "";

        String lower = withoutNumbers.toLowerCase();
        if (lower.length() <= 7) return capitalizeFirst(lower);
        return capitalizeFirst(lower.substring(0, 6)) + " " + capitalizeFirst(lower.substring(6));
    }

    private String capitalizeFirst(String str) {
        if (str == null || str.isEmpty()) return str;
        return str.substring(0, 1).toUpperCase() + str.substring(1).toLowerCase();
    }

    private void showWeatherByTime() {
        Calendar calendar = Calendar.getInstance();
        int hour = calendar.get(Calendar.HOUR_OF_DAY);
        int month = calendar.get(Calendar.MONTH);

        String weatherEmoji = (hour >= 6 && hour < 18) ? "☀️" : "🌙";
        String weatherText;

        if (month == Calendar.DECEMBER || month == Calendar.JANUARY || month == Calendar.FEBRUARY) {
            weatherText = "❄️ Neige";
        } else if (month >= Calendar.MARCH && month <= Calendar.MAY) {
            weatherText = "🌤️ Ensoleillé";
        } else if (month >= Calendar.JUNE && month <= Calendar.AUGUST) {
            weatherText = "☀️ Chaud";
        } else {
            weatherText = "🌧️ Pluvieux";
        }

        int temp = 15 + (int)(Math.random() * 15);
        txtWeather.setText(weatherEmoji + " " + weatherText + ", " + temp + "°C");
    }

    private void setupDashboardImages() {
        if (recyclerDashImages != null) {
            List<DashboardImageItem> images = dbHelper.getAllDashboardImages();
            if (images != null && !images.isEmpty()) {
                recyclerDashImages.setLayoutManager(
                        new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
                DashboardMemberAdapter adapter = new DashboardMemberAdapter(this, images);
                recyclerDashImages.setAdapter(adapter);
            }
        }
    }

    private void setupAlbum() {
        if (recyclerAlbumMember != null) {
            List<AlbumItem> albumItems = dbHelper.getAllAlbumItems();
            if (albumItems != null && !albumItems.isEmpty()) {
                recyclerAlbumMember.setLayoutManager(
                        new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
                MemberAlbumAdapter adapter = new MemberAlbumAdapter(this, albumItems);
                recyclerAlbumMember.setAdapter(adapter);
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        setupDashboardImages();
        setupAlbum();
    }
}

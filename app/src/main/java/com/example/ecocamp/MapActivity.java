package com.example.ecocamp;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.MediaController;
import android.widget.Toast;
import android.widget.VideoView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.text.TextWatcher;
import android.text.Editable;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import org.osmdroid.api.IMapController;
import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider;
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay;

import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;

public class MapActivity extends AppCompatActivity {

    private MapView mapView;
    private MyLocationNewOverlay locationOverlay;
    private EditText editSearch;
    private Button btnSearch;
    private List<Marker> allMarkers;
    private List<MarkerInfo> markerInfoList;

    private View videoOverlayContainer;
    private VideoView embeddedVideoView;
    private View btnCloseVideo;
    private TextView tvVideoTitle;

    private DatabaseHelper dbHelper;
    // 🔹 Map pour associer chaque nom de camping à sa vidéo spécifique (URI string)
    private Map<String, String> campingVideos = new HashMap<>();

    // 🔹 Déclarer les layouts de navigation
    private LinearLayout navHome, navBooking, navProfile, navAI, navMap;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Configuration.getInstance().setUserAgentValue(getPackageName());
        setContentView(R.layout.activity_map);
        
        dbHelper = new DatabaseHelper(this);

        NavigationHelper.setupNavigation(this, R.id.imgMap);

        // 🔹 Liaison des layouts de navigation
        navHome = findViewById(R.id.nav_home);
        navBooking = findViewById(R.id.nav_booking);
        navProfile = findViewById(R.id.nav_profile);
        navAI = findViewById(R.id.nav_assistant);
        navMap = findViewById(R.id.nav_map);

        setupNavigation();

        mapView = findViewById(R.id.mapView);
        mapView.setTileSource(TileSourceFactory.MAPNIK);
        mapView.setMultiTouchControls(true);

        IMapController mapController = mapView.getController();
        mapController.setZoom(7.2);
        GeoPoint tunis = new GeoPoint(35.9, 9.5);
        mapController.setCenter(tunis);

        // Initialiser les listes
        allMarkers = new ArrayList<>();
        markerInfoList = new ArrayList<>();

        // Initialiser le mapping des vidéos (Hardcoded legacy)
        initCampingVideos();
        
        // Initialiser la barre de recherche
        initSearchBar();

        // الأذونات
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 1);
        } else {
            showUserLocation();
        }

        // 🌳 Ajouter tous les campings avec leurs vidéos spécifiques (Legacy)
        // Note: You might want to remove these if you fully migrate to DB, but keeping for now as requested.

        
        // Load campings from DB
        loadMapMarkersFromDb();

        // Init embedded video
        videoOverlayContainer = findViewById(R.id.video_overlay_container);
        embeddedVideoView = findViewById(R.id.map_video_view);
        btnCloseVideo = findViewById(R.id.btn_close_video);
        tvVideoTitle = findViewById(R.id.tv_video_title);
        
        btnCloseVideo.setOnClickListener(v -> closeVideoPlayer());

    }

    // 🔹 Initialiser le mapping nom de camping -> ressource vidéo URI String
    private void initCampingVideos() {
        String pkg = "android.resource://" + getPackageName() + "/";
        campingVideos.put("Dar Sana - Béni Khédache", pkg + R.raw.camping);
        campingVideos.put("Camping Douz ABDELMOULA", pkg + R.raw.douz);
        campingVideos.put("Camping Douz Mars", pkg + R.raw.mars);
    }
    
    // Load markers from database
    private void loadMapMarkersFromDb() {
        List<CampingSite> sites = dbHelper.getAllCampingSites();
        for (CampingSite site : sites) {
            // Only add if it has valid coordinates (simple check)
            if (site.getLatitude() != 0.0 && site.getLongitude() != 0.0) {
                ajouterCampingAvecVideo(site.getLatitude(), site.getLongitude(), site.getName(), site.getVideoUri());
            }
        }
    }

    // 🔹 MÉTHODE PRINCIPALE POUR LA NAVIGATION
    private void setupNavigation() {
        // Vérifier que tous les layouts de navigation existent
        if (navHome != null) {
            navHome.setOnClickListener(v -> openHome());
        }

        if (navBooking != null) {
            navBooking.setOnClickListener(v -> openBooking());
        }

        if (navProfile != null) {
            navProfile.setOnClickListener(v -> openProfile());
        }

        if (navAI != null) {
            navAI.setOnClickListener(v -> openAI());
        }

        if (navMap != null) {
            navMap.setOnClickListener(v -> openMap());
        }
    }

    // 🔹 MÉTHODES DE NAVIGATION
    private void openHome() {
        Intent intent = new Intent(this, DashboardActivity.class);
        startActivity(intent);
        finish(); // Fermer la page Map après navigation
    }

    private void openBooking() {
        Intent intent = new Intent(this, BookingActivity.class);
        // Passer l'email si disponible
        SharedPreferences prefs = getSharedPreferences("ecocampPrefs", MODE_PRIVATE);
        String email = prefs.getString("userEmail", null);
        if (email != null) {
            intent.putExtra("userEmail", email);
        }
        startActivity(intent);
    }

    private void openProfile() {
        Intent intent = new Intent(this, ProfileActivity.class);
        // Passer l'email depuis SharedPreferences
        SharedPreferences prefs = getSharedPreferences("ecocampPrefs", MODE_PRIVATE);
        String email = prefs.getString("userEmail", null);
        if (email != null) {
            intent.putExtra("userEmail", email);
        }
        startActivity(intent);
    }

    private void openAI() {
        Intent intent = new Intent(this, AssistantActivity.class);
        startActivity(intent);
    }

    private void openMap() {
        // On est déjà sur la page Map, donc on peut afficher un message
        Toast.makeText(this, "Vous êtes déjà sur la carte", Toast.LENGTH_SHORT).show();
    }

    private void initSearchBar() {
        editSearch = findViewById(R.id.editSearch);
        btnSearch = findViewById(R.id.btnSearch);

        // 🔹 Recherche au clic sur le bouton
        if (btnSearch != null) {
            btnSearch.setOnClickListener(v -> performSearch());
        }

        // 🔹 Recherche en temps réel pendant la saisie
        if (editSearch != null) {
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

            // 🔹 Recherche avec la touche Entrée
            editSearch.setOnEditorActionListener((v, actionId, event) -> {
                performSearch();
                return true;
            });
        }
    }

    private void performSearch() {
        if (editSearch == null) return;

        String query = editSearch.getText().toString().trim().toLowerCase();

        // Retirer tous les marqueurs de camping (garder seulement locationOverlay)
        mapView.getOverlays().clear();
        if (locationOverlay != null) {
            mapView.getOverlays().add(locationOverlay);
        }

        if (query.isEmpty()) {
            // Si la recherche est vide, afficher tous les marqueurs
            for (Marker marker : allMarkers) {
                mapView.getOverlays().add(marker);
            }
        } else {
            // Filtrer les marqueurs par nom ou coordinates
            for (MarkerInfo markerInfo : markerInfoList) {
                boolean matchName = markerInfo.name.toLowerCase().contains(query);
                boolean matchCoord = false;
                try {
                     GeoPoint pos = markerInfo.marker.getPosition();
                     String latStr = String.valueOf(pos.getLatitude());
                     String lonStr = String.valueOf(pos.getLongitude());
                     if (latStr.contains(query) || lonStr.contains(query)) {
                         matchCoord = true;
                     }
                } catch(Exception e){}

                if (matchName || matchCoord) {
                    mapView.getOverlays().add(markerInfo.marker);
                }
            }
        }

        mapView.invalidate();
    }

    private void showUserLocation() {
        locationOverlay = new MyLocationNewOverlay(new GpsMyLocationProvider(this), mapView);
        locationOverlay.enableMyLocation();
        locationOverlay.enableFollowLocation();
        mapView.getOverlays().add(locationOverlay);
    }

    private void showVideo(String campingName) {
        String videoUriStr = campingVideos.get(campingName);
        if (videoUriStr == null || videoUriStr.isEmpty()) {
            Toast.makeText(this, "Vidéo non disponible pour " + campingName, Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            Uri videoUri;
            if (videoUriStr.startsWith("/")) {
                 videoUri = Uri.fromFile(new java.io.File(videoUriStr));
            } else {
                 videoUri = Uri.parse(videoUriStr);
            }
            
            videoOverlayContainer.setVisibility(View.VISIBLE);
            embeddedVideoView.setVideoURI(videoUri);
            if(tvVideoTitle != null) {
                tvVideoTitle.setText(campingName);
            }

            MediaController mediaController = new MediaController(this);
            mediaController.setAnchorView(embeddedVideoView);
            embeddedVideoView.setMediaController(mediaController);

            embeddedVideoView.start();
        } catch (Exception e) {
            Toast.makeText(this, "Erreur lecture vidéo: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
    
    private void closeVideoPlayer() {
        if (embeddedVideoView != null) {
            embeddedVideoView.stopPlayback();
        }
        if (videoOverlayContainer != null) {
            videoOverlayContainer.setVisibility(View.GONE);
        }
    }

    private void ajouterCampingAvecVideo(double lat, double lon, String nom, String videoUri) {
        // If specific videoUri provided (from DB), store it
        if (videoUri != null && !videoUri.isEmpty()) {
            campingVideos.put(nom, videoUri);
        }
        
        // Avoid duplicate markers if name exists? 
        // For now, let's just add. A more robust way would be to check proximity or ID.
        
        GeoPoint point = new GeoPoint(lat, lon);
        Marker marker = new Marker(mapView);
        marker.setPosition(point);
        marker.setTitle(nom);
        marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
        marker.setOnMarkerClickListener((marker1, mapView) -> {
            showVideo(nom);
            return true;
        });
        mapView.getOverlays().add(marker);
        allMarkers.add(marker);
        markerInfoList.add(new MarkerInfo(marker, nom));
    }

    // Classe helper pour stocker les informations des marqueurs
    private static class MarkerInfo {
        Marker marker;
        String name;

        MarkerInfo(Marker marker, String name) {
            this.marker = marker;
            this.name = name;
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 1 && grantResults.length > 0
                && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            showUserLocation();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        mapView.onResume();
        // Refresh markers from DB to catch updates from Admin
        loadMapMarkersFromDb();
        mapView.invalidate();
    }

    @Override
    protected void onPause() {
        super.onPause();
        mapView.onPause();
    }
}
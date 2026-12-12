package com.example.ecocamp;

import android.app.Dialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ManageVideosActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private DatabaseHelper dbHelper;
    private VideoManagementAdapter adapter;
    private List<CampingSite> campingList;

    private static final int REQUEST_PICK_VIDEO = 101;
    
    // Variables pour le Dialog
    private TextView tvVideoStatus;
    private Uri tempVideoUri;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_videos);

        dbHelper = new DatabaseHelper(this);
        recyclerView = findViewById(R.id.recycler_video_manage);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        Button btnAdd = findViewById(R.id.btn_add_new_video_camping);
        btnAdd.setOnClickListener(v -> showManageDialog(null));

        loadData();
    }

    private void loadData() {
        campingList = dbHelper.getAllCampingSites();
        adapter = new VideoManagementAdapter(this, campingList, this::showManageDialog);
        recyclerView.setAdapter(adapter);
    }

    private void showManageDialog(CampingSite site) {
        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.dialog_video_map);
        dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));

        EditText etName = dialog.findViewById(R.id.et_dialog_name);
        EditText etPrice = dialog.findViewById(R.id.et_dialog_price);
        EditText etLat = dialog.findViewById(R.id.et_dialog_lat);
        EditText etLon = dialog.findViewById(R.id.et_dialog_lon);
        tvVideoStatus = dialog.findViewById(R.id.tv_video_status);
        Button btnPick = dialog.findViewById(R.id.btn_dialog_pick);
        Button btnDeleteVideo = dialog.findViewById(R.id.btn_dialog_delete_video);
        Button btnSave = dialog.findViewById(R.id.btn_dialog_save);
        Button btnDeleteCamping = dialog.findViewById(R.id.btn_dialog_delete_camping);

        // Pre-fill if editing
        if (site != null) {
            etName.setText(site.getName());
            etPrice.setText(String.valueOf(site.getPrice()));
            if (site.getLatitude() != 0) etLat.setText(String.valueOf(site.getLatitude()));
            if (site.getLongitude() != 0) etLon.setText(String.valueOf(site.getLongitude()));
            
            tempVideoUri = null;
            if (site.getVideoUri() != null && !site.getVideoUri().isEmpty()) {
                tvVideoStatus.setText("Vidéo actuelle définie");
                tempVideoUri = Uri.parse(site.getVideoUri());
                btnDeleteVideo.setVisibility(android.view.View.VISIBLE);
            } else {
                tvVideoStatus.setText("Aucune vidéo");
                btnDeleteVideo.setVisibility(android.view.View.GONE);
            }
            btnSave.setText("Mettre à jour la BD");
            btnDeleteCamping.setVisibility(android.view.View.VISIBLE);
        } else {
            dialog.findViewById(R.id.dialog_title).setVisibility(android.view.View.VISIBLE);
            ((TextView)dialog.findViewById(R.id.dialog_title)).setText("Ajouter Nouveau");
            btnSave.setText("Ajouter dans la BD");
            btnDeleteVideo.setVisibility(android.view.View.GONE);
            btnDeleteCamping.setVisibility(android.view.View.GONE);
        }

        btnPick.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Video.Media.EXTERNAL_CONTENT_URI);
            startActivityForResult(intent, REQUEST_PICK_VIDEO);
        });

        btnDeleteVideo.setOnClickListener(v -> {
            tempVideoUri = null;
            tvVideoStatus.setText("Aucune vidéo (sera supprimée)");
            btnDeleteVideo.setVisibility(android.view.View.GONE);
        });
        
        btnDeleteCamping.setOnClickListener(v -> {
            if (site != null) {
                boolean deleted = dbHelper.deleteCampingSite(site.getId());
                if (deleted) {
                    Toast.makeText(this, "Camping supprimé", Toast.LENGTH_SHORT).show();
                    loadData();
                    dialog.dismiss();
                } else {
                    Toast.makeText(this, "Erreur suppression", Toast.LENGTH_SHORT).show();
                }
            }
        });

        btnSave.setOnClickListener(v -> {
            try {
                String name = etName.getText().toString();
                String priceStr = etPrice.getText().toString();
                
                if (name.isEmpty() || priceStr.isEmpty()) {
                    Toast.makeText(this, "Nom et Prix requis", Toast.LENGTH_SHORT).show();
                    return;
                }
                
                double price = Double.parseDouble(priceStr);
                double lat = 0.0, lon = 0.0;
                
                String latStr = etLat.getText().toString().replace(",", ".");
                String lonStr = etLon.getText().toString().replace(",", ".");

                if (!latStr.isEmpty()) lat = Double.parseDouble(latStr);
                if (!lonStr.isEmpty()) lon = Double.parseDouble(lonStr);
                
                String videoUriStr = "";
                if (tempVideoUri != null) {
                    // Check if it's already a file path (starts with / or has file scheme)
                    // If it's a content URI, we need to save it.
                    // If we are editing and didn't change video, tempVideoUri might be the old file path.
                    if (tempVideoUri.toString().startsWith("content://")) {
                         String savedPath = ImageStorageUtil.saveVideoToAppStorage(this, tempVideoUri, "camp_videos");
                         if (savedPath != null) {
                             videoUriStr = savedPath; // Save the absolute path
                         } else {
                             // Fallback to URI string if save fails, though likely won't work later
                             videoUriStr = tempVideoUri.toString(); 
                         }
                    } else {
                        // Already a file path or other (e.g. from existing DB load)
                        videoUriStr = tempVideoUri.toString();
                    }
                }

                // Update or Add
                boolean success;
                if (site != null) {
                    success = dbHelper.updateCampingSite(site.getId(), name, price, site.getImageUri(), videoUriStr, lat, lon, site.getDescription());
                } else {
                    // New site
                     success = dbHelper.addCampingSite(name, price, "", videoUriStr, lat, lon, "");
                }
                
                if (success) {
                    Toast.makeText(this, site != null ? "Mise à jour réussie !" : "Ajouté avec succès !", Toast.LENGTH_SHORT).show();
                    loadData(); // Refresh list
                    dialog.dismiss();
                } else {
                    Toast.makeText(this, "Erreur BD", Toast.LENGTH_SHORT).show();
                }

            } catch (NumberFormatException e) {
                Toast.makeText(this, "Format de nombre invalide", Toast.LENGTH_SHORT).show();
            }
        });

        dialog.show();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_PICK_VIDEO && resultCode == RESULT_OK && data != null) {
            Uri originalUri = data.getData();
            // Optional: Copy video to app storage if needed for better persistence
            // For now, using the URI directly as typically read permission persists for a while or we rely on content provider
            // Ideally use ImageStorageUtil logic but adapted for Video.
            // Assuming simple URI works for now as per user request "je peut trouver dans le galerie"
            
            tempVideoUri = originalUri;
            if (tvVideoStatus != null) tvVideoStatus.setText("Nouvelle vidéo sélectionnée");
        }
    }
}

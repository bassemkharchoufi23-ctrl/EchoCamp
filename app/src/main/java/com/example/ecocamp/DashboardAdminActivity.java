package com.example.ecocamp;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Build.VERSION;
import android.os.Build.VERSION_CODES;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;
import android.provider.MediaStore;

public class DashboardAdminActivity extends AppCompatActivity {

    private static final int REQUEST_IMAGE_PICK = 1;
    private static final int REQUEST_PERMISSION = 100;
    private static final int REQUEST_VIDEO_PICK = 4; // New Request Code

    private ImageView campingImage;
    private Button selectImageButton;
    private EditText campingNameEditText;
    private EditText campingPriceEditText;
    // New Fields
    private Button addButton;
    private Button viewCampingsButton;
    private Button viewReservationsButton;
    private RecyclerView recyclerView;

    private AdminCampingAdapter adapter;

    private Uri imageUri;
    private DatabaseHelper dbHelper;

    // Dashboard Images
    private static final int REQUEST_DASH_IMAGE_PICK = 2;
    private ImageView imgDashPreview;
    private Button btnSelectDashImage, btnAddDashImage;
    private EditText editDashImageName;
    private RecyclerView recyclerDashImages;
    private Uri dashImageUri;
    private DashboardImageAdapter dashAdapter;

    // Album Manager
    private static final int REQUEST_ALBUM_IMAGE_PICK = 3;
    private ImageView imgAlbumPreview;
    private Button btnSelectAlbumImage, btnAddAlbumItem;
    private EditText editAlbumName;
    private RecyclerView recyclerAlbumItems;
    private Uri albumImageUri;
    private AdminAlbumAdapter albumAdapter;
    private int selectedAlbumId = -1;

    private int selectedId = -1; // Pour modification/suppression

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard_admin);

        // ✅ Initialisation de la base de données
        dbHelper = new DatabaseHelper(this);

        // 🔹 Initialisation des vues
        campingImage = findViewById(R.id.camping_image);
        selectImageButton = findViewById(R.id.select_image_button);
        campingNameEditText = findViewById(R.id.camping_name_edittext);
        campingPriceEditText = findViewById(R.id.camping_price_edittext);
        
        addButton = findViewById(R.id.add_button);
        viewCampingsButton = findViewById(R.id.view_campings_button);
        viewReservationsButton = findViewById(R.id.view_reservations_button);
        recyclerView = findViewById(R.id.admin_recycler_view);

        // 🔹 Init Dashboard Image Views
        imgDashPreview = findViewById(R.id.img_dashboard_preview);
        btnSelectDashImage = findViewById(R.id.btn_select_dash_image);
        btnAddDashImage = findViewById(R.id.btn_add_dash_image);
        editDashImageName = findViewById(R.id.edit_dash_image_name);
        recyclerDashImages = findViewById(R.id.recycler_dashboard_images);

        // 🔹 Init Album Manager Views
        imgAlbumPreview = findViewById(R.id.img_album_preview);
        btnSelectAlbumImage = findViewById(R.id.btn_select_album_image);
        btnAddAlbumItem = findViewById(R.id.btn_add_album_item);
        editAlbumName = findViewById(R.id.edit_album_name);
        recyclerAlbumItems = findViewById(R.id.recycler_album_items);


        // 🔹 Bouton pour sélectionner une image
        selectImageButton.setOnClickListener(v -> {
            if (VERSION.SDK_INT >= VERSION_CODES.TIRAMISU) {
                if (checkSelfPermission(Manifest.permission.READ_MEDIA_IMAGES) != PackageManager.PERMISSION_GRANTED) {
                    requestPermissions(new String[]{Manifest.permission.READ_MEDIA_IMAGES}, REQUEST_PERMISSION);
                    return;
                }
            } else {
                if (checkSelfPermission(Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                    requestPermissions(new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, REQUEST_PERMISSION);
                    return;
                }
            }
            openGallery();
        });

        // 🔹 Bouton pour ajouter ou mettre à jour un camping
        // 🔹 Bouton pour ajouter ou mettre à jour un camping
        addButton.setOnClickListener(v -> addOrUpdateCampingSite());

        // 🔹 Bouton pour voir les campings ajoutés
        viewCampingsButton.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardAdminActivity.this, ViewCampingsActivity.class);
            startActivity(intent);
        });

        viewReservationsButton.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardAdminActivity.this, AdminReservationsActivity.class);
            startActivity(intent);
        });
        
        Button btnManageVideos = findViewById(R.id.btn_manage_videos);
        if (btnManageVideos != null) {
            btnManageVideos.setOnClickListener(v -> {
                Intent intent = new Intent(DashboardAdminActivity.this, ManageVideosActivity.class);
                startActivity(intent);
            });
        }

        // 🔹 Dashboard Image Logic
        btnSelectDashImage.setOnClickListener(v -> openGalleryForDash());
        btnAddDashImage.setOnClickListener(v -> addDashboardImage());

        setupDashboardRecycler();

        // 🔹 Album Manager Logic
        btnSelectAlbumImage.setOnClickListener(v -> openGalleryForAlbum());
        btnAddAlbumItem.setOnClickListener(v -> addOrUpdateAlbumItem());

        setupAlbumRecycler();



        // 🔹 Configuration du RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new AdminCampingAdapter(this, dbHelper.getAllCampingSites(), new AdminCampingAdapter.OnItemClickListener() {
            @Override
            public void onEditClick(CampingSite site) {
                onEdit(site);
            }

            @Override
            public void onDeleteClick(CampingSite site) {
                onDelete(site.getId());
            }
        });
        recyclerView.setAdapter(adapter);
    }

    private void onEdit(CampingSite site) {
        // Logique pour éditer un camping
        selectedId = site.getId();
        campingNameEditText.setText(site.getName());
        campingPriceEditText.setText(String.valueOf(site.getPrice()));
        
        imageUri = Uri.parse(site.getImageUri());
        campingImage.setImageURI(imageUri);
        addButton.setText("Update");
    }

    private void onDelete(int id) {
        // Logique pour supprimer un camping
        dbHelper.deleteCampingSite(id);
        adapter = new AdminCampingAdapter(this, dbHelper.getAllCampingSites(), new AdminCampingAdapter.OnItemClickListener() {
            @Override
            public void onEditClick(CampingSite site) {
                onEdit(site);
            }

            @Override
            public void onDeleteClick(CampingSite site) {
                onDelete(site.getId());
            }
        });
        recyclerView.setAdapter(adapter);
        Toast.makeText(this, "Camping deleted", Toast.LENGTH_SHORT).show();
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, REQUEST_IMAGE_PICK);
    }

    private void addOrUpdateCampingSite() {
        String name = campingNameEditText.getText().toString();
        String priceString = campingPriceEditText.getText().toString();

        if (name.isEmpty() || priceString.isEmpty() || imageUri == null) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        double price = Double.parseDouble(priceString);
        
        double lat = 0.0, lon = 0.0;
        // Map/Video logic moved to ManageVideosActivity

        // Save image to app's private storage to avoid SecurityException
        String savedImagePath = ImageStorageUtil.saveImageToAppStorage(this, imageUri, "campings");
        if (savedImagePath == null) {
            Toast.makeText(this, "Error saving image", Toast.LENGTH_SHORT).show();
            return;
        }

        if (selectedId == -1) {
            // Ajout d'un nouveau camping
            boolean isInserted = dbHelper.addCampingSite(name, price, savedImagePath, "", 0.0, 0.0, "");
            if (isInserted) Toast.makeText(this, "Camping added", Toast.LENGTH_SHORT).show();



            else Toast.makeText(this, "Error adding camping", Toast.LENGTH_SHORT).show();
        } else {
            // Mise à jour
            boolean isUpdated = dbHelper.updateCampingSite(selectedId, name, price, savedImagePath, "", lat, lon, ""); // Cannot update video/map here anymore
            if (isUpdated) Toast.makeText(this, "Camping updated (Use Manage Video for map)", Toast.LENGTH_SHORT).show();
            else Toast.makeText(this, "Error updating camping", Toast.LENGTH_SHORT).show();

            selectedId = -1;
            addButton.setText("Add");
        }

        clearFields();
    }

    private void clearFields() {
        campingNameEditText.setText("");
        campingPriceEditText.setText("");
        campingImage.setImageResource(R.drawable.camping);
        imageUri = null;
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_IMAGE_PICK && resultCode == RESULT_OK && data != null) {
            imageUri = data.getData();
            campingImage.setImageURI(imageUri);
        } else if (requestCode == REQUEST_DASH_IMAGE_PICK && resultCode == RESULT_OK && data != null) {
            dashImageUri = data.getData();
            imgDashPreview.setImageURI(dashImageUri);
        } else if (requestCode == REQUEST_ALBUM_IMAGE_PICK && resultCode == RESULT_OK && data != null) {
            albumImageUri = data.getData();
            imgAlbumPreview.setImageURI(albumImageUri);
        } else if (requestCode == REQUEST_ALBUM_IMAGE_PICK && resultCode == RESULT_OK && data != null) {
            albumImageUri = data.getData();
            imgAlbumPreview.setImageURI(albumImageUri);
        }
    }

    // ... (Existing methods) ...

    private void openGalleryForAlbum() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, REQUEST_ALBUM_IMAGE_PICK);
    }

    private void addOrUpdateAlbumItem() {
        String name = editAlbumName.getText().toString();
        if (name.isEmpty() || (albumImageUri == null && selectedAlbumId == -1)) {
            Toast.makeText(this, "Please fill name and select image", Toast.LENGTH_SHORT).show();
            return;
        }

        if (selectedAlbumId == -1) {
            // Add
            if (dbHelper.getAllAlbumItems().size() >= 4) {
                Toast.makeText(this, "Maximum 4 items allowed in Album", Toast.LENGTH_SHORT).show();
                return;
            }
            // Save image to app's private storage
            String savedImagePath = ImageStorageUtil.saveImageToAppStorage(this, albumImageUri, "album");
            if (savedImagePath == null) {
                Toast.makeText(this, "Error saving image", Toast.LENGTH_SHORT).show();
                return;
            }
            boolean success = dbHelper.addAlbumItem(name, savedImagePath);
            if (success) Toast.makeText(this, "Album Item Added", Toast.LENGTH_SHORT).show();
        } else {
            // Update
            if (albumImageUri == null) {
                 Toast.makeText(this, "Please select image again for update", Toast.LENGTH_SHORT).show();
                 return;
            }
            // Save image to app's private storage
            String savedImagePath = ImageStorageUtil.saveImageToAppStorage(this, albumImageUri, "album");
            if (savedImagePath == null) {
                Toast.makeText(this, "Error saving image", Toast.LENGTH_SHORT).show();
                return;
            }
            boolean success = dbHelper.updateAlbumItem(selectedAlbumId, name, savedImagePath);
            if (success) Toast.makeText(this, "Album Item Updated", Toast.LENGTH_SHORT).show();
            
            selectedAlbumId = -1;
            btnAddAlbumItem.setText("Add to Album");
        }
        
        editAlbumName.setText("");
        imgAlbumPreview.setImageResource(R.drawable.camping);
        albumImageUri = null;
        setupAlbumRecycler();
    }

    private void setupAlbumRecycler() {
        recyclerAlbumItems.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        albumAdapter = new AdminAlbumAdapter(this, dbHelper.getAllAlbumItems(), new AdminAlbumAdapter.OnItemClickListener() {
            @Override
            public void onEditClick(AlbumItem item) {
                selectedAlbumId = item.getId();
                editAlbumName.setText(item.getName());
                albumImageUri = Uri.parse(item.getImageUri());
                imgAlbumPreview.setImageURI(albumImageUri);
                btnAddAlbumItem.setText("Update Album Item");
            }

            @Override
            public void onDeleteClick(AlbumItem item) {
                dbHelper.deleteAlbumItem(item.getId());
                setupAlbumRecycler();
            }
        });
        recyclerAlbumItems.setAdapter(albumAdapter);
    }

    private void openGalleryForDash() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, REQUEST_DASH_IMAGE_PICK);
    }

    private void addDashboardImage() {
        if (dashImageUri == null) {
            Toast.makeText(this, "Please select an image", Toast.LENGTH_SHORT).show();
            return;
        }
        String name = editDashImageName.getText().toString();
        // Save image to app's private storage
        String savedImagePath = ImageStorageUtil.saveImageToAppStorage(this, dashImageUri, "dashboard");
        if (savedImagePath == null) {
            Toast.makeText(this, "Error saving image", Toast.LENGTH_SHORT).show();
            return;
        }
        boolean success = dbHelper.addDashboardImage(name, savedImagePath);
        if (success) {
            Toast.makeText(this, "Image Added to Dashboard", Toast.LENGTH_SHORT).show();
            imgDashPreview.setImageResource(R.drawable.camping);
            editDashImageName.setText("");
            dashImageUri = null;
            setupDashboardRecycler();
        } else {
            Toast.makeText(this, "Error adding image", Toast.LENGTH_SHORT).show();
        }
    }

    private void setupDashboardRecycler() {
        recyclerDashImages.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        dashAdapter = new DashboardImageAdapter(this, dbHelper.getAllDashboardImages(), item -> {
            dbHelper.deleteDashboardImage(item.getId());
            setupDashboardRecycler(); // Refresh
        });
        recyclerDashImages.setAdapter(dashAdapter);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_PERMISSION && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            openGallery();
        }
    }
}

package com.example.ecocamp;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class AddEditCampingActivity extends AppCompatActivity {

    public static final String EXTRA_ID = "com.example.ecocamp.EXTRA_ID";
    public static final String EXTRA_NAME = "com.example.ecocamp.EXTRA_NAME";
    public static final String EXTRA_PRICE = "com.example.ecocamp.EXTRA_PRICE";
    public static final String EXTRA_IMAGE_URI = "com.example.ecocamp.EXTRA_IMAGE_URI";
    public static final String EXTRA_VIDEO_URI = "com.example.ecocamp.EXTRA_VIDEO_URI";
    public static final String EXTRA_LAT = "com.example.ecocamp.EXTRA_LAT";
    public static final String EXTRA_LON = "com.example.ecocamp.EXTRA_LON";
    public static final String EXTRA_DESC = "com.example.ecocamp.EXTRA_DESC";

    private EditText editName;
    private EditText editPrice;
    private EditText editImageUri;
    private EditText editVideoUri;
    private EditText editLat;
    private EditText editLon;
    private EditText editDesc;

    private DatabaseHelper dbHelper;
    private int campingId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_camping);

        dbHelper = new DatabaseHelper(this);

        editName = findViewById(R.id.edit_name);
        editPrice = findViewById(R.id.edit_price);
        editImageUri = findViewById(R.id.edit_image_uri);
        editVideoUri = findViewById(R.id.edit_video_uri);
        editLat = findViewById(R.id.edit_lat);
        editLon = findViewById(R.id.edit_lon);
        editDesc = findViewById(R.id.edit_desc);
        Button btnSave = findViewById(R.id.btn_save);

        Intent intent = getIntent();
        if (intent.hasExtra(EXTRA_ID)) {
            setTitle("Modifier Camping");
            campingId = intent.getIntExtra(EXTRA_ID, -1);
            editName.setText(intent.getStringExtra(EXTRA_NAME));
            editPrice.setText(String.valueOf(intent.getDoubleExtra(EXTRA_PRICE, 0.0)));
            editImageUri.setText(intent.getStringExtra(EXTRA_IMAGE_URI));
            editVideoUri.setText(intent.getStringExtra(EXTRA_VIDEO_URI));
            editLat.setText(String.valueOf(intent.getDoubleExtra(EXTRA_LAT, 0.0)));
            editLon.setText(String.valueOf(intent.getDoubleExtra(EXTRA_LON, 0.0)));
            editDesc.setText(intent.getStringExtra(EXTRA_DESC));
        } else {
            setTitle("Ajouter Camping");
        }

        btnSave.setOnClickListener(v -> saveCamping());
    }

    private void saveCamping() {
        String name = editName.getText().toString().trim();
        String priceStr = editPrice.getText().toString().trim();
        String imageUri = editImageUri.getText().toString().trim();
        String videoUri = editVideoUri.getText().toString().trim();
        String latStr = editLat.getText().toString().trim();
        String lonStr = editLon.getText().toString().trim();
        String desc = editDesc.getText().toString().trim();

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(priceStr)) {
            Toast.makeText(this, "Veuillez remplir le nom et le prix", Toast.LENGTH_SHORT).show();
            return;
        }

        double price = Double.parseDouble(priceStr);
        double lat = latStr.isEmpty() ? 0.0 : Double.parseDouble(latStr);
        double lon = lonStr.isEmpty() ? 0.0 : Double.parseDouble(lonStr);

        boolean success;
        if (campingId != -1) {
            success = dbHelper.updateCampingSite(campingId, name, price, imageUri, videoUri, lat, lon, desc);
        } else {
            success = dbHelper.addCampingSite(name, price, imageUri, videoUri, lat, lon, desc);
        }

        if (success) {
            Toast.makeText(this, "Enregistré avec succès", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Erreur lors de l'enregistrement", Toast.LENGTH_SHORT).show();
        }
    }
}

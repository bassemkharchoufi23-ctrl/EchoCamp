package com.example.ecocamp;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import java.util.List;

public class ViewCampingsActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private AdminCampingAdapter adapter;
    private DatabaseHelper dbHelper;
    private List<CampingSite> campingList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_campings);

        dbHelper = new DatabaseHelper(this);
        recyclerView = findViewById(R.id.camping_recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // 🔹 Back Button
        findViewById(R.id.back_button).setOnClickListener(v -> finish());

        loadCampings();
    }

    private void loadCampings() {
        campingList = dbHelper.getAllCampingSites();

        adapter = new AdminCampingAdapter(this, campingList, new AdminCampingAdapter.OnItemClickListener() {
            @Override
            public void onEditClick(CampingSite site) {
                showEditDialog(site);
            }

            @Override
            public void onDeleteClick(CampingSite site) {
                new AlertDialog.Builder(ViewCampingsActivity.this)
                        .setTitle("Supprimer")
                        .setMessage("Voulez-vous vraiment supprimer " + site.getName() + " ?")
                        .setPositiveButton("Oui", (dialog, which) -> {
                            boolean deleted = dbHelper.deleteCampingSite(site.getId());
                            if (deleted) {
                                Toast.makeText(ViewCampingsActivity.this, "Supprimé", Toast.LENGTH_SHORT).show();
                                loadCampings(); // recharge la liste
                            } else {
                                Toast.makeText(ViewCampingsActivity.this, "Erreur", Toast.LENGTH_SHORT).show();
                            }
                        })
                        .setNegativeButton("Non", null)
                        .show();
            }
        });

        recyclerView.setAdapter(adapter);
    }

    private void showEditDialog(CampingSite site) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_edit_camping, null);
        builder.setView(dialogView);

        EditText editName = dialogView.findViewById(R.id.edit_camping_name);
        EditText editPrice = dialogView.findViewById(R.id.edit_camping_price);
        ImageView editImage = dialogView.findViewById(R.id.edit_camping_image);

        editName.setText(site.getName());
        editPrice.setText(String.valueOf(site.getPrice()));
        editImage.setImageURI(Uri.parse(site.getImageUri()));

        builder.setTitle("Modifier Camping")
                .setPositiveButton("Enregistrer", (dialog, which) -> {
                    String newName = editName.getText().toString();
                    double newPrice = Double.parseDouble(editPrice.getText().toString());
                    String newImageUri = site.getImageUri(); // Pour l’instant on garde la même image

                    boolean updated = dbHelper.updateCampingSite(site.getId(), newName, newPrice, newImageUri);
                    if (updated) {
                        Toast.makeText(ViewCampingsActivity.this, "Modifié", Toast.LENGTH_SHORT).show();
                        loadCampings();
                    } else {
                        Toast.makeText(ViewCampingsActivity.this, "Erreur", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Annuler", null)
                .show();
    }
}

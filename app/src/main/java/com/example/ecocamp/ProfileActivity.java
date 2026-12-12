package com.example.ecocamp;

import androidx.appcompat.app.AppCompatActivity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.text.TextWatcher;
import android.text.Editable;
import java.util.ArrayList;
import java.util.List;

public class ProfileActivity extends AppCompatActivity {

    private TextView txtEmail;
    private LinearLayout listReservations, listComments;
    private Button btnSearch, btnBookTour;
    private EditText editSearch;
    private DatabaseHelper db;

    private String currentUserEmail;
    private List<ReservationItem> allReservations;
    private List<CommentItem> allComments;
    private String selectedCampNameForComment; // إضافة متغير لتخزين اسم المكان للتعليق
    private android.net.Uri selectedCommentImageUri;
    private android.widget.ImageView imgCommentPreview;
    private android.net.Uri photoUri;

    private final androidx.activity.result.ActivityResultLauncher<String> pickImageLauncher =
            registerForActivityResult(new androidx.activity.result.contract.ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    selectedCommentImageUri = uri;
                    if (imgCommentPreview != null) {
                        imgCommentPreview.setImageURI(uri);
                        imgCommentPreview.setVisibility(android.view.View.VISIBLE);
                    }
                }
            });

    private final androidx.activity.result.ActivityResultLauncher<android.net.Uri> takePictureLauncher =
            registerForActivityResult(new androidx.activity.result.contract.ActivityResultContracts.TakePicture(), success -> {
                if (success) {
                    selectedCommentImageUri = photoUri;
                    if (imgCommentPreview != null) {
                        imgCommentPreview.setImageURI(photoUri);
                        imgCommentPreview.setVisibility(android.view.View.VISIBLE);
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            setContentView(R.layout.activity_profile);

            // CONFIGURATION DE LA NAVIGATION
            NavigationHelper.setupNavigation(this, R.id.imgProfile);

            db = new DatabaseHelper(this);

            // Initialiser les vues avec vérification
            txtEmail = findViewById(R.id.txtEmail);
            listReservations = findViewById(R.id.listReservations);
            listComments = findViewById(R.id.listComments);
            editSearch = findViewById(R.id.editSearch);
            btnSearch = findViewById(R.id.btnSearch);
            btnBookTour = findViewById(R.id.btnBookTour);

            // Vérifier que toutes les vues sont trouvées
            if (txtEmail == null || listReservations == null || listComments == null ||
                    editSearch == null || btnSearch == null || btnBookTour == null) {
                Toast.makeText(this, "Erreur: certaines vues sont introuvables", Toast.LENGTH_LONG).show();
                return;
            }

            // Initialiser les listes
            allReservations = new ArrayList<>();
            allComments = new ArrayList<>();

            // Récupérer l'email depuis SharedPreferences ou Intent
            currentUserEmail = getIntent().getStringExtra("userEmail");
            if(currentUserEmail == null) {
                SharedPreferences prefs = getSharedPreferences("ecocampPrefs", MODE_PRIVATE);
                currentUserEmail = prefs.getString("userEmail", null);
            }
            if(currentUserEmail == null || currentUserEmail.isEmpty()) {
                currentUserEmail = "inconnu@example.com";
            }

            txtEmail.setText("Email : " + currentUserEmail);

            // Initialiser la barre de recherche d'abord
            initSearchBar();

            // Charger les données (qui utiliseront la recherche)
            loadReservations();
            loadComments();

            btnBookTour.setOnClickListener(v -> {
                Intent intent = new Intent(ProfileActivity.this, BookingActivity.class);
                intent.putExtra("userEmail", currentUserEmail);
                startActivity(intent);
            });

        } catch (Exception e) {
            Toast.makeText(this, "Erreur lors du chargement: " + e.getMessage(), Toast.LENGTH_LONG).show();
            e.printStackTrace();
        }
    }

    private void initSearchBar() {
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
    }

    private void performSearch() {
        String query = editSearch.getText().toString().trim().toLowerCase();
        filterReservations(query);
        filterComments(query);
    }

    private void filterReservations(String query) {
        listReservations.removeAllViews();

        if (allReservations.isEmpty()) {
            TextView tv = new TextView(this);
            tv.setText("Vous n'avez pas encore de réservation.");
            tv.setTextSize(14);
            tv.setPadding(16, 16, 16, 16);
            tv.setTextColor(0xFF666666);
            listReservations.addView(tv);
            return;
        }

        boolean hasResults = false;
        for (ReservationItem item : allReservations) {
            if (query.isEmpty() || item.campName.toLowerCase().contains(query) ||
                    item.date.toLowerCase().contains(query)) {
                LinearLayout reservationLayout = new LinearLayout(this);
                reservationLayout.setOrientation(LinearLayout.VERTICAL);
                reservationLayout.setPadding(16, 12, 16, 12);
                reservationLayout.setBackgroundColor(0xFFE8F5E9);
                android.view.ViewGroup.MarginLayoutParams params = new android.view.ViewGroup.MarginLayoutParams(
                        android.view.ViewGroup.MarginLayoutParams.MATCH_PARENT,
                        android.view.ViewGroup.MarginLayoutParams.WRAP_CONTENT
                );
                params.setMargins(0, 0, 0, 12);
                reservationLayout.setLayoutParams(params);

                TextView campNameView = new TextView(this);
                campNameView.setText("🏕️ " + item.campName);
                campNameView.setTextSize(16);
                campNameView.setTextColor(0xFF2E7D32);
                campNameView.setTypeface(null, android.graphics.Typeface.BOLD);
                campNameView.setPadding(0, 0, 0, 4);

                TextView dateView = new TextView(this);
                dateView.setText("📅 Date : " + item.date);
                dateView.setTextSize(14);
                dateView.setTextColor(0xFF555555);
                dateView.setPadding(0, 0, 0, 0);

                reservationLayout.addView(campNameView);
                reservationLayout.addView(dateView);

                TextView statusView = new TextView(this);
                String statusText = item.status == null ? "pending" : item.status;
                statusView.setText("Statut : " + statusText);
                statusView.setTextSize(14);
                statusView.setPadding(0, 6, 0, 0);
                if (statusText.equalsIgnoreCase("accepted")) {
                    statusView.setTextColor(0xFF4CAF50);
                } else if (statusText.equalsIgnoreCase("rejected")) {
                    statusView.setTextColor(0xFFF44336);
                } else if (statusText.equalsIgnoreCase("paid")) {
                    statusView.setTextColor(0xFF2196F3);
                } else {
                    statusView.setTextColor(0xFFFF9800);
                }
                reservationLayout.addView(statusView);

                // Admin comment (if any)
                if (item.adminComment != null && !item.adminComment.trim().isEmpty()) {
                    TextView commentView = new TextView(this);
                    commentView.setText("💬 Message admin : " + item.adminComment.trim());
                    commentView.setTextSize(13);
                    commentView.setTextColor(0xFF555555);
                    commentView.setPadding(0, 4, 0, 0);
                    reservationLayout.addView(commentView);
                }

                // Cancel button: allowed whenever status is still pending
                if (statusText.equalsIgnoreCase("pending")) {
                    Button btnCancel = new Button(this);
                    btnCancel.setText("Annuler la réservation");
                    btnCancel.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFFF57C00));
                    btnCancel.setTextColor(0xFFFFFFFF);
                    btnCancel.setAllCaps(false);
                    btnCancel.setTextSize(14);
                    btnCancel.setHeight((int) (40 * getResources().getDisplayMetrics().density / getResources().getDisplayMetrics().density));

                    btnCancel.setOnClickListener(v -> {
                        boolean ok = db.deleteReservation(currentUserEmail, item.campName, item.date);
                        if (ok) {
                            Toast.makeText(this, "Réservation annulée.", Toast.LENGTH_SHORT).show();
                            loadReservations();
                        } else {
                            Toast.makeText(this, "Échec de l'annulation de la réservation.", Toast.LENGTH_SHORT).show();
                        }
                    });

                    reservationLayout.addView(btnCancel);
                }

                if (statusText.equalsIgnoreCase("accepted")) {
                    Button btnPay = new Button(this);
                    btnPay.setText("Payer");
                    btnPay.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFFFFA000));
                    btnPay.setTextColor(0xFFFFFFFF);
                    btnPay.setAllCaps(false);
                    btnPay.setTextSize(14);
                    btnPay.setHeight((int) (40 * getResources().getDisplayMetrics().density / getResources().getDisplayMetrics().density));
                    btnPay.setOnClickListener(v -> {
                        showPaymentDialog(item.campName, item.date);
                    });
                    reservationLayout.addView(btnPay);
                } else if (statusText.equalsIgnoreCase("rejected")) {
                    TextView rejectedInfo = new TextView(this);
                    rejectedInfo.setText("❌ Votre réservation a été refusée par l'administrateur.");
                    rejectedInfo.setTextSize(12);
                    rejectedInfo.setTextColor(0xFF555555);
                    rejectedInfo.setPadding(0, 4, 0, 0);
                    reservationLayout.addView(rejectedInfo);

                    Button btnOkRejected = new Button(this);
                    btnOkRejected.setText("OK");
                    btnOkRejected.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFF9E9E9E));
                    btnOkRejected.setTextColor(0xFFFFFFFF);
                    btnOkRejected.setAllCaps(false);
                    btnOkRejected.setTextSize(14);
                    btnOkRejected.setHeight((int) (40 * getResources().getDisplayMetrics().density / getResources().getDisplayMetrics().density));
                    btnOkRejected.setOnClickListener(v -> {
                        Toast.makeText(this, "Statut refusé vu par le membre.", Toast.LENGTH_SHORT).show();
                    });
                    reservationLayout.addView(btnOkRejected);
                } else if (statusText.equalsIgnoreCase("paid")) {
                    TextView confirmedText = new TextView(this);
                    confirmedText.setText("✅ Réservation payée et confirmée.");
                    confirmedText.setTextSize(12);
                    confirmedText.setTextColor(0xFF555555);
                    reservationLayout.addView(confirmedText);
                }

                if (statusText.equalsIgnoreCase("paid")) {
                    Button btnAddCommentLocal = new Button(this);
                    btnAddCommentLocal.setText("Ajouter un commentaire");
                    btnAddCommentLocal.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFF2E7D32));
                    btnAddCommentLocal.setTextColor(0xFFFFFFFF);
                    btnAddCommentLocal.setAllCaps(false);
                    btnAddCommentLocal.setTextSize(14);
                    btnAddCommentLocal.setHeight((int) (40 * getResources().getDisplayMetrics().density / getResources().getDisplayMetrics().density));

                    // حفظ اسم المكان للمستخدم عند النقر على الزر
                    final String campNameForComment = item.campName;
                    btnAddCommentLocal.setOnClickListener(v -> {
                        selectedCampNameForComment = campNameForComment;
                        showAddCommentDialog();
                    });

                    reservationLayout.addView(btnAddCommentLocal);
                }

                listReservations.addView(reservationLayout);
                hasResults = true;
            }
        }

        if (!hasResults && !query.isEmpty()) {
            TextView tv = new TextView(this);
            tv.setText("Aucune réservation trouvée.");
            tv.setTextSize(14);
            tv.setPadding(16, 16, 16, 16);
            tv.setTextColor(0xFF666666);
            listReservations.addView(tv);
        }
    }

    private void filterComments(String query) {
        listComments.removeAllViews();

        if (allComments.isEmpty()) {
            TextView tv = new TextView(this);
            tv.setText("Aucun commentaire pour le moment.");
            tv.setTextSize(14);
            tv.setPadding(16, 16, 16, 16);
            tv.setTextColor(0xFF666666);
            listComments.addView(tv);
            return;
        }

        boolean hasResults = false;
        for (CommentItem item : allComments) {
            if (query.isEmpty() ||
                    item.email.toLowerCase().contains(query) ||
                    item.comment.toLowerCase().contains(query) ||
                    (item.campName != null && item.campName.toLowerCase().contains(query))) { // إضافة البحث باسم المكان

                LinearLayout commentLayout = new LinearLayout(this);
                commentLayout.setOrientation(LinearLayout.VERTICAL);
                commentLayout.setPadding(16, 12, 16, 12);
                commentLayout.setBackgroundColor(0xFFF5F5F5);
                android.view.ViewGroup.MarginLayoutParams params = new android.view.ViewGroup.MarginLayoutParams(
                        android.view.ViewGroup.MarginLayoutParams.MATCH_PARENT,
                        android.view.ViewGroup.MarginLayoutParams.WRAP_CONTENT
                );
                params.setMargins(0, 0, 0, 12);
                commentLayout.setLayoutParams(params);

                // عرض اسم المكان إذا كان موجودًا
                if (item.campName != null && !item.campName.isEmpty()) {
                    TextView campNameView = new TextView(this);
                    campNameView.setText("🏕️ " + item.campName);
                    campNameView.setTextSize(15);
                    campNameView.setTextColor(0xFF2E7D32);
                    campNameView.setTypeface(null, android.graphics.Typeface.BOLD);
                    campNameView.setPadding(0, 0, 0, 4);
                    commentLayout.addView(campNameView);
                }

                TextView emailView = new TextView(this);
                emailView.setText("👤 " + item.email);
                emailView.setTextSize(14);
                emailView.setTextColor(0xFF555555);

                TextView starsView = new TextView(this);
                starsView.setText(getStarsString(item.rating));
                starsView.setTextSize(16);
                starsView.setTextColor(0xFFFFA500);
                starsView.setPadding(0, 4, 0, 4);

                TextView commentView = new TextView(this);
                commentView.setText(item.comment);
                commentView.setTextSize(14);
                commentView.setTextColor(0xFF333333);
                commentView.setPadding(0, 4, 0, 8);

                commentLayout.addView(emailView);
                commentLayout.addView(starsView);
                commentLayout.addView(commentView);

                if (item.imageUri != null && !item.imageUri.isEmpty()) {
                    android.widget.ImageView imgView = new android.widget.ImageView(this);
                    LinearLayout.LayoutParams imgParams = new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            400);
                    imgParams.setMargins(0, 8, 0, 0);
                    imgView.setLayoutParams(imgParams);
                    imgView.setScaleType(android.widget.ImageView.ScaleType.CENTER_CROP);
                    try {
                        // Handle both file paths and content URIs safely
                        if (item.imageUri.startsWith("/")) {
                            // It's a file path from app storage
                            imgView.setImageURI(android.net.Uri.fromFile(new java.io.File(item.imageUri)));
                        } else {
                            // It's a content URI or other URI
                            imgView.setImageURI(android.net.Uri.parse(item.imageUri));
                        }
                        commentLayout.addView(imgView);
                    } catch (SecurityException se) {
                        android.util.Log.w("ProfileActivity", "No permission to read image: " + item.imageUri, se);
                        // Fallback: show placeholder or skip
                    } catch (Exception e) {
                        android.util.Log.e("ProfileActivity", "Failed to load comment image", e);
                    }
                }

                listComments.addView(commentLayout);
                hasResults = true;
            }
        }

        if (!hasResults && !query.isEmpty()) {
            TextView tv = new TextView(this);
            tv.setText("Aucun commentaire trouvé.");
            tv.setTextSize(14);
            tv.setPadding(16, 16, 16, 16);
            tv.setTextColor(0xFF666666);
            listComments.addView(tv);
        }
    }

    private void loadReservations() {
        try {
            allReservations.clear();

            if (currentUserEmail == null || currentUserEmail.isEmpty() || currentUserEmail.equals("inconnu@example.com")) {
                SharedPreferences prefs = getSharedPreferences("ecocampPrefs", MODE_PRIVATE);
                currentUserEmail = prefs.getString("userEmail", null);
                if (currentUserEmail != null && !currentUserEmail.isEmpty()) {
                    if (txtEmail != null) {
                        txtEmail.setText("Email : " + currentUserEmail);
                    }
                }
            }

            if (currentUserEmail != null && !currentUserEmail.isEmpty() && !currentUserEmail.equals("inconnu@example.com")) {
                Cursor cursor = db.getReservations(currentUserEmail);

                if (cursor != null && cursor.getCount() > 0) {
                    while (cursor.moveToNext()) {
                        try {
                            String camp = cursor.getString(cursor.getColumnIndex("campName"));
                            String date = cursor.getString(cursor.getColumnIndex("date"));
                            String status = "pending";
                            String adminComment = null;
                            try {
                                int idx = cursor.getColumnIndex("status");
                                if (idx >= 0) status = cursor.getString(idx);
                            } catch (Exception e) {}
                            try {
                                int cIdx = cursor.getColumnIndex("adminComment");
                                if (cIdx >= 0) {
                                    adminComment = cursor.getString(cIdx);
                                }
                            } catch (Exception e) {}
                            allReservations.add(new ReservationItem(camp, date, status, adminComment));
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                    cursor.close();
                } else if (cursor != null) {
                    cursor.close();
                }
            }

            if (listReservations != null) {
                performSearch();
            }
        } catch (Exception e) {
            e.printStackTrace();
            if (listReservations != null) {
                TextView tv = new TextView(this);
                tv.setText("Erreur lors du chargement des réservations");
                tv.setTextColor(0xFFFF0000);
                listReservations.addView(tv);
            }
        }
    }

    private void loadComments() {
        try {
            allComments.clear();
            Cursor cursor = db.getComments();

            if (cursor != null && cursor.getCount() > 0) {
                while (cursor.moveToNext()) {
                    try {
                        String email = cursor.getString(cursor.getColumnIndex("userEmail"));
                        String comment = cursor.getString(cursor.getColumnIndex("comment"));
                        int rating = 0;
                        String campName = null;
                        String imageUri = null;

                        try {
                            int ratingIndex = cursor.getColumnIndex("rating");
                            if (ratingIndex >= 0) {
                                rating = cursor.getInt(ratingIndex);
                            }
                        } catch (Exception e) {
                            rating = 0;
                        }

                        try {
                            int campIndex = cursor.getColumnIndex("campName");
                            if (campIndex >= 0) {
                                campName = cursor.getString(campIndex);
                            }
                        } catch (Exception e) {
                            // قد لا يكون حقل campName موجودًا في جدول التعليقات القديم
                        }

                        try {
                            int imageIndex = cursor.getColumnIndex("image_uri");
                            if (imageIndex >= 0) {
                                imageUri = cursor.getString(imageIndex);
                            }
                        } catch (Exception e) {}

                        allComments.add(new CommentItem(email, comment, rating, campName, imageUri));
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
                cursor.close();
            } else if (cursor != null) {
                cursor.close();
            }

            if (listComments != null) {
                performSearch();
            }
        } catch (Exception e) {
            e.printStackTrace();
            if (listComments != null) {
                TextView tv = new TextView(this);
                tv.setText("Erreur lors du chargement des commentaires");
                tv.setTextColor(0xFFFF0000);
                listComments.addView(tv);
            }
        }
    }

    private void showAddCommentDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);

        // عرض اسم المكان في عنوان الحوار
        String dialogTitle = "Ajouter un commentaire";
        if (selectedCampNameForComment != null && !selectedCampNameForComment.isEmpty()) {
            dialogTitle = "Commentaire pour : " + selectedCampNameForComment;
        }
        builder.setTitle(dialogTitle);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 40, 50, 10);

        // عرض اسم المكان في الحوار
        if (selectedCampNameForComment != null && !selectedCampNameForComment.isEmpty()) {
            TextView campNameView = new TextView(this);
            campNameView.setText("🏕️ Lieu : " + selectedCampNameForComment);
            campNameView.setTextSize(16);
            campNameView.setTextColor(0xFF2E7D32);
            campNameView.setTypeface(null, android.graphics.Typeface.BOLD);
            campNameView.setPadding(0, 0, 0, 15);
            layout.addView(campNameView);
        }

        TextView ratingLabel = new TextView(this);
        ratingLabel.setText("Note (étoiles) :");
        ratingLabel.setTextSize(16);
        ratingLabel.setPadding(0, 0, 0, 10);

        LinearLayout starsLayout = new LinearLayout(this);
        starsLayout.setOrientation(LinearLayout.HORIZONTAL);
        starsLayout.setPadding(0, 0, 0, 20);

        final int[] selectedRating = {0};
        TextView[] starViews = new TextView[5];

        for (int i = 0; i < 5; i++) {
            final int starIndex = i + 1;
            TextView star = new TextView(this);
            star.setText("☆");
            star.setTextSize(40);
            star.setPadding(5, 0, 5, 0);
            star.setTextColor(0xFFCCCCCC);
            starViews[i] = star;

            star.setOnClickListener(v -> {
                selectedRating[0] = starIndex;
                for (int j = 0; j < 5; j++) {
                    if (j < starIndex) {
                        starViews[j].setText("★");
                        starViews[j].setTextColor(0xFFFFA500);
                    } else {
                        starViews[j].setText("☆");
                        starViews[j].setTextColor(0xFFCCCCCC);
                    }
                }
            });

            starsLayout.addView(star);
        }

        EditText input = new EditText(this);
        input.setHint("Écrire votre commentaire ici...");
        input.setMinLines(3);
        input.setPadding(10, 10, 10, 10);

        Button btnSelectImage = new Button(this);
        btnSelectImage.setText("📷 Ajouter une photo");
        btnSelectImage.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFF2E7D32));
        btnSelectImage.setTextColor(0xFFFFFFFF);

        imgCommentPreview = new android.widget.ImageView(this);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(200, 200);
        params.setMargins(0, 10, 0, 10);
        imgCommentPreview.setLayoutParams(params);
        imgCommentPreview.setVisibility(android.view.View.GONE);

        btnSelectImage.setOnClickListener(v -> {
            showImageSourceDialog();
        });

        layout.addView(ratingLabel);
        layout.addView(starsLayout);
        layout.addView(input);
        layout.addView(btnSelectImage);
        layout.addView(imgCommentPreview);

        builder.setView(layout);

        builder.setPositiveButton("Envoyer", (dialog, which) -> {
            String text = input.getText().toString().trim();
            if(text.isEmpty()) {
                Toast.makeText(this, "Commentaire vide", Toast.LENGTH_SHORT).show();
                return;
            }

            if(selectedRating[0] == 0) {
                Toast.makeText(this, "Veuillez sélectionner une note", Toast.LENGTH_SHORT).show();
                return;
            }

            // Save comment image to app storage if present
            String imagePath = null;
            if (selectedCommentImageUri != null) {
                imagePath = ImageStorageUtil.saveImageToAppStorage(this, selectedCommentImageUri, "comments");
                if (imagePath == null) {
                    Toast.makeText(this, "Erreur lors de la sauvegarde de l'image", Toast.LENGTH_SHORT).show();
                    return;
                }
            }

            // إضافة التعليق مع اسم المكان
            boolean success = db.addCommentWithCampName(currentUserEmail, text, selectedRating[0], selectedCampNameForComment, imagePath);

            if (success) {
                Toast.makeText(this, "Commentaire ajouté avec succès !", Toast.LENGTH_SHORT).show();

                // Reset les variables
                selectedCampNameForComment = null;
                selectedCommentImageUri = null;
                imgCommentPreview = null;

                // Recharger les commentaires
                loadComments();
            } else {
                Toast.makeText(this, "Échec de l'ajout du commentaire", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Annuler", (dialog, which) -> {
            selectedCampNameForComment = null;
            selectedCommentImageUri = null;
            imgCommentPreview = null;
        });
        builder.show();
    }

    private void showPaymentDialog(String campName, String date) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        android.view.View dialogView = android.view.LayoutInflater.from(this).inflate(R.layout.dialog_payment, null, false);
        builder.setView(dialogView);
        AlertDialog dialog = builder.create();
        dialog.show();

        TextView txtSummary = dialogView.findViewById(R.id.txtSummary);
        com.google.android.material.textfield.TextInputEditText etName = dialogView.findViewById(R.id.etName);
        com.google.android.material.textfield.TextInputEditText etNumber = dialogView.findViewById(R.id.etNumber);
        com.google.android.material.textfield.TextInputEditText etExpiry = dialogView.findViewById(R.id.etExpiry);
        com.google.android.material.textfield.TextInputEditText etCvv = dialogView.findViewById(R.id.etCvv);
        android.widget.CheckBox chkTerms = dialogView.findViewById(R.id.chkTerms);
        android.widget.Button btnPay = dialogView.findViewById(R.id.btnPay);
        android.widget.Button btnCancel = dialogView.findViewById(R.id.btnCancel);

        txtSummary.setText("Paiement pour " + campName + " — " + date);

        etNumber.addTextChangedListener(new android.text.TextWatcher() {
            boolean editing;
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(android.text.Editable s) {
                if (editing) return;
                editing = true;
                String digits = s.toString().replaceAll("\\D+", "");
                StringBuilder grouped = new StringBuilder();
                for (int i = 0; i < digits.length(); i++) {
                    if (i > 0 && i % 4 == 0) grouped.append(' ');
                    grouped.append(digits.charAt(i));
                }
                etNumber.setText(grouped.toString());
                etNumber.setSelection(etNumber.getText().length());
                editing = false;
            }
        });

        etExpiry.addTextChangedListener(new android.text.TextWatcher() {
            boolean editing;
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(android.text.Editable s) {
                if (editing) return;
                editing = true;
                String digits = s.toString().replaceAll("\\D+", "");
                if (digits.length() >= 3) {
                    String mm = digits.substring(0, Math.min(2, digits.length()));
                    String yy = digits.substring(2, Math.min(4, digits.length()));
                    String out = yy.isEmpty() ? mm : (mm + "/" + yy);
                    etExpiry.setText(out);
                    etExpiry.setSelection(out.length());
                }
                editing = false;
            }
        });

        btnPay.setOnClickListener(v -> {
            String name = etName.getText() != null ? etName.getText().toString().trim() : "";
            String number = etNumber.getText() != null ? etNumber.getText().toString().replace(" ", "").trim() : "";
            String expiry = etExpiry.getText() != null ? etExpiry.getText().toString().trim() : "";
            String cvv = etCvv.getText() != null ? etCvv.getText().toString().trim() : "";
            if (name.isEmpty()) {
                Toast.makeText(this, "Veuillez saisir le nom sur la carte", Toast.LENGTH_SHORT).show();
                return;
            }
            if (number.length() < 12 || !isValidCardNumber(number)) {
                Toast.makeText(this, "Numéro de carte invalide", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!expiry.matches("^(0[1-9]|1[0-2])/\\d{2}$")) {
                Toast.makeText(this, "Expiration invalide (MM/AA)", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!cvv.matches("^\\d{3,4}$")) {
                Toast.makeText(this, "CVV invalide", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!chkTerms.isChecked()) {
                Toast.makeText(this, "Veuillez accepter les conditions", Toast.LENGTH_SHORT).show();
                return;
            }
            boolean ok = db.updateReservationStatus(currentUserEmail, campName, date, "paid");
            if (ok) {
                Toast.makeText(this, "Paiement effectué. Réservation confirmée.", Toast.LENGTH_SHORT).show();
                loadReservations();
                dialog.dismiss();
            } else {
                Toast.makeText(this, "Échec du paiement", Toast.LENGTH_SHORT).show();
            }
        });
        btnCancel.setOnClickListener(v -> dialog.dismiss());
    }

    private boolean isValidCardNumber(String number) {
        int sum = 0;
        boolean alt = false;
        for (int i = number.length() - 1; i >= 0; i--) {
            int n = number.charAt(i) - '0';
            if (alt) {
                n *= 2;
                if (n > 9) n -= 9;
            }
            sum += n;
            alt = !alt;
        }
        return sum % 10 == 0;
    }

    private String getStarsString(int rating) {
        StringBuilder stars = new StringBuilder();
        for (int i = 0; i < 5; i++) {
            if (i < rating) {
                stars.append("★");
            } else {
                stars.append("☆");
            }
        }
        return stars.toString();
    }

    private static class ReservationItem {
        String campName;
        String date;
        String status;
        String adminComment;

        ReservationItem(String campName, String date, String status, String adminComment) {
            this.campName = campName;
            this.date = date;
            this.status = status;
            this.adminComment = adminComment;
        }
    }

    private static class CommentItem {
        String email;
        String comment;
        int rating;
        String campName;
        String imageUri;

        CommentItem(String email, String comment, int rating, String campName, String imageUri) {
            this.email = email;
            this.comment = comment;
            this.rating = rating;
            this.campName = campName;
            this.imageUri = imageUri;
        }
    }

    private void showImageSourceDialog() {
        String[] options = {"📷 Prendre une photo", "🖼️ Choisir depuis la galerie"};
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Ajouter une photo au commentaire");
        builder.setItems(options, (dialog, which) -> {
            if (which == 0) {
                // Check camera permission
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
                    if (checkSelfPermission(android.Manifest.permission.CAMERA) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                        requestPermissions(new String[]{android.Manifest.permission.CAMERA}, 102);
                        return;
                    }
                }
                launchCamera();
            } else {
                // Check read permission
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                    if (checkSelfPermission(android.Manifest.permission.READ_MEDIA_IMAGES) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                        requestPermissions(new String[]{android.Manifest.permission.READ_MEDIA_IMAGES}, 103);
                        return;
                    }
                } else if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
                    if (checkSelfPermission(android.Manifest.permission.READ_EXTERNAL_STORAGE) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                        requestPermissions(new String[]{android.Manifest.permission.READ_EXTERNAL_STORAGE}, 103);
                        return;
                    }
                }
                pickImageLauncher.launch("image/*");
            }
        });
        builder.show();
    }

    private void launchCamera() {
        try {
            java.io.File photoFile = createImageFile();
            if (photoFile != null) {
                photoUri = androidx.core.content.FileProvider.getUriForFile(this,
                        getPackageName() + ".fileprovider",
                        photoFile);
                takePictureLauncher.launch(photoUri);
            }
        } catch (java.io.IOException ex) {
            Toast.makeText(this, "Erreur lors de la création du fichier image", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @androidx.annotation.NonNull String[] permissions, @androidx.annotation.NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 102) {
            // Camera permission result
            if (grantResults.length > 0 && grantResults[0] == android.content.pm.PackageManager.PERMISSION_GRANTED) {
                launchCamera();
            } else {
                Toast.makeText(this, "Permission caméra refusée", Toast.LENGTH_SHORT).show();
            }
        } else if (requestCode == 103) {
            // Read storage permission result
            if (grantResults.length > 0 && grantResults[0] == android.content.pm.PackageManager.PERMISSION_GRANTED) {
                pickImageLauncher.launch("image/*");
            } else {
                Toast.makeText(this, "Permission d'accès aux images refusée", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private java.io.File createImageFile() throws java.io.IOException {
        String timeStamp = new java.text.SimpleDateFormat("yyyyMMdd_HHmmss", java.util.Locale.US).format(new java.util.Date());
        String imageFileName = "JPEG_" + timeStamp + "_";
        java.io.File storageDir = getExternalFilesDir(android.os.Environment.DIRECTORY_PICTURES);
        return java.io.File.createTempFile(
                imageFileName,
                ".jpg",
                storageDir
        );
    }

    @Override
    protected void onResume() {
        super.onResume();
        SharedPreferences prefs = getSharedPreferences("ecocampPrefs", MODE_PRIVATE);
        String emailFromPrefs = prefs.getString("userEmail", null);
        if (emailFromPrefs != null && !emailFromPrefs.isEmpty()) {
            currentUserEmail = emailFromPrefs;
            if (txtEmail != null) {
                txtEmail.setText("Email : " + currentUserEmail);
            }
        }
        loadReservations();
        loadComments();
    }
}

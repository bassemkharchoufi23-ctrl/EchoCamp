package com.example.ecocamp;

import androidx.appcompat.app.AppCompatActivity;

import android.app.DatePickerDialog;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Calendar;
import java.util.List;

public class ReservationFormActivity extends AppCompatActivity {

    private EditText editName, editCamp, editDate, editNumPeople, editNights, editPhone;
    private TextView txtPricePerNight, txtTotalPrice, txtPerPerson;
    private Button btnSubmit;
    private double pricePerNight = 0.0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reservation_form);

        editName = findViewById(R.id.editName);
        editPhone = findViewById(R.id.editPhone);
        editCamp = findViewById(R.id.editCamp);
        editDate = findViewById(R.id.editDate);
        editNights = findViewById(R.id.editNights);
        editNumPeople = findViewById(R.id.editNumPeople);
        txtPricePerNight = findViewById(R.id.txtPricePerNight);
        txtTotalPrice = findViewById(R.id.txtTotalPrice);
        txtPerPerson = findViewById(R.id.txtPerPerson);
        btnSubmit = findViewById(R.id.btnSubmit);

        // Get data from intent
        String campName = getIntent().getStringExtra("campName");
        String date = getIntent().getStringExtra("date");
        String emailFromIntent = getIntent().getStringExtra("email");

        // Si l'email n'est pas dans l'Intent, le récupérer depuis SharedPreferences
        String email;
        if (emailFromIntent == null || emailFromIntent.isEmpty()) {
            SharedPreferences prefs = getSharedPreferences("ecocampPrefs", MODE_PRIVATE);
            email = prefs.getString("userEmail", null);
        } else {
            email = emailFromIntent;
        }

        final String finalEmail = email;

        editCamp.setText(campName);
        if (date != null && !date.isEmpty()) {
            editDate.setText(date);
        }

        // DatePicker avec validation de date non passée
        editDate.setOnClickListener(v -> {
            final Calendar cal = Calendar.getInstance();
            Calendar today = Calendar.getInstance(); // Pour obtenir la date d'aujourd'hui
            today.set(Calendar.HOUR_OF_DAY, 0);
            today.set(Calendar.MINUTE, 0);
            today.set(Calendar.SECOND, 0);
            today.set(Calendar.MILLISECOND, 0);

            String cur = editDate.getText().toString();
            if (!TextUtils.isEmpty(cur) && cur.contains("/")) {
                try {
                    String[] parts = cur.split("/");
                    int d = Integer.parseInt(parts[0]);
                    int m = Integer.parseInt(parts[1]) - 1;
                    int y = Integer.parseInt(parts[2]);
                    cal.set(y, m, d);
                } catch (Exception ignored) { }
            }

            int yy = cal.get(Calendar.YEAR);
            int mm = cal.get(Calendar.MONTH);
            int dd = cal.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog picker = new DatePickerDialog(ReservationFormActivity.this,
                    (view, year, month, dayOfMonth) -> {
                        Calendar selectedDate = Calendar.getInstance();
                        selectedDate.set(year, month, dayOfMonth, 0, 0, 0);
                        selectedDate.set(Calendar.MILLISECOND, 0);

                        // Vérifier que la date n'est pas passée
                        if (selectedDate.before(today)) {
                            Toast.makeText(ReservationFormActivity.this,
                                    "لا يمكن حجز تاريخ مضى. الرجاء اختيار تاريخ من اليوم فصاعداً",
                                    Toast.LENGTH_LONG).show();
                            return;
                        }

                        String sel = String.format("%02d/%02d/%04d", dayOfMonth, month + 1, year);
                        editDate.setText(sel);
                    }, yy, mm, dd);

            // Définir la date minimum comme aujourd'hui
            picker.getDatePicker().setMinDate(today.getTimeInMillis());
            picker.show();
        });

        // Récupérer le prix depuis la base de données
        DatabaseHelper db = new DatabaseHelper(this);
        pricePerNight = 0.0;
        List<Camping> campings = db.getAllCampings();
        if (campings != null) {
            for (Camping c : campings) {
                if (c.getName() != null && c.getName().equals(campName)) {
                    pricePerNight = c.getPrice();
                    break;
                }
            }
        }

        txtPricePerNight.setText("Prix par nuit: " + pricePerNight + " DT");

        TextWatcher calcWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) { computeAndShow(); }

            @Override
            public void afterTextChanged(Editable s) { }

            private void computeAndShow() {
                int nights = 1;
                int people = 1;

                String nightsStr = editNights.getText().toString();
                String peopleStr = editNumPeople.getText().toString();

                if (!TextUtils.isEmpty(nightsStr)) {
                    try {
                        nights = Integer.parseInt(nightsStr);
                        if (nights < 1) nights = 1;
                    } catch (NumberFormatException ignored) {
                        nights = 1;
                    }
                }
                if (!TextUtils.isEmpty(peopleStr)) {
                    try {
                        people = Integer.parseInt(peopleStr);
                        if (people < 1) people = 1;
                    } catch (NumberFormatException ignored) {
                        people = 1;
                    }
                }

                double total = pricePerNight * nights * people;
                double perPerson = people > 0 ? total / people : total;

                txtTotalPrice.setText("Prix total: " + String.format("%.2f", total) + " DT");
                txtPerPerson.setText("Prix par personne: " + String.format("%.2f", perPerson) + " DT");
            }
        };

        editNights.addTextChangedListener(calcWatcher);
        editNumPeople.addTextChangedListener(calcWatcher);

        editNights.setText("1");
        editNumPeople.setText("1");

        btnSubmit.setOnClickListener(v -> {
            String name = editName.getText().toString();
            String phone = editPhone.getText().toString();
            String selectedDateStr = editDate.getText().toString();
            String nightsStr = editNights.getText().toString();
            String peopleStr = editNumPeople.getText().toString();
            int nights = 1;
            int people = 1;
            try { nights = Integer.parseInt(nightsStr); } catch (Exception ignored) {}
            try { people = Integer.parseInt(peopleStr); } catch (Exception ignored) {}

            // Validations des champs obligatoires
            if (name.isEmpty()) {
                Toast.makeText(this, "Veuillez entrer votre nom", Toast.LENGTH_SHORT).show();
                return;
            }

            if (phone.isEmpty() || phone.length() != 8) {
                Toast.makeText(this, "Veuillez entrer un numéro de téléphone valide (8 chiffres)", Toast.LENGTH_SHORT).show();
                return;
            }

            if (selectedDateStr.isEmpty()) {
                Toast.makeText(this, "Veuillez sélectionner une date", Toast.LENGTH_SHORT).show();
                return;
            }

            // Validation de la date (ne doit pas être passée)
            try {
                String[] parts = selectedDateStr.split("/");
                int d = Integer.parseInt(parts[0]);
                int m = Integer.parseInt(parts[1]) - 1;
                int y = Integer.parseInt(parts[2]);

                Calendar selectedDate = Calendar.getInstance();
                selectedDate.set(y, m, d, 0, 0, 0);
                selectedDate.set(Calendar.MILLISECOND, 0);

                Calendar today = Calendar.getInstance();
                today.set(Calendar.HOUR_OF_DAY, 0);
                today.set(Calendar.MINUTE, 0);
                today.set(Calendar.SECOND, 0);
                today.set(Calendar.MILLISECOND, 0);

                if (selectedDate.before(today)) {
                    Toast.makeText(this,
                            "Vous ne pouvez pas réserver une date passée!ً",
                            Toast.LENGTH_LONG).show();
                    return;
                }
            } catch (Exception e) {
                Toast.makeText(this, "Format de date invalide", Toast.LENGTH_SHORT).show();
                return;
            }

            String emailToUse = finalEmail;
            if (emailToUse == null || emailToUse.isEmpty()) {
                SharedPreferences prefs = getSharedPreferences("ecocampPrefs", MODE_PRIVATE);
                emailToUse = prefs.getString("userEmail", null);
            }

            if (emailToUse == null || emailToUse.isEmpty()) {
                Toast.makeText(this, "Erreur: email non trouvé. Veuillez vous reconnecter.", Toast.LENGTH_LONG).show();
                return;
            }

            // Vérifier si la date est déjà réservée
            if (db.isCampReserved(campName, selectedDateStr)) {
                Toast.makeText(this, "Cette date et cette place sont déjà réservées. Veuillez choisir une autre date.", Toast.LENGTH_LONG).show();
                return;
            }

            // Ajouter la réservation à la base de données
            boolean isAdded = db.addBooking(emailToUse, campName, selectedDateStr, phone);

            if (isAdded) {
                double total = pricePerNight * nights;
                Toast.makeText(this, "Réservation soumise pour " + name + " — Total: " + String.format("%.2f", total) + " DT", Toast.LENGTH_LONG).show();
                finish();
            } else {
                Toast.makeText(this, "Échec de l'enregistrement de la réservation", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
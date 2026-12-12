package com.example.ecocamp;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

public class RegisterActivity extends AppCompatActivity {

    EditText emailInput, passwordInput, confirmPasswordInput;
    Spinner spinnerRole;
    Button registerBtn;
    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        // Lier les vues
        emailInput = findViewById(R.id.email);
        passwordInput = findViewById(R.id.password);
        confirmPasswordInput = findViewById(R.id.confirmPassword);
        spinnerRole = findViewById(R.id.spinnerRole);
        registerBtn = findViewById(R.id.registerBtn);
        db = new DatabaseHelper(this);

        // Remplir le spinner avec les rôles
        String[] roles = {"Utilisateur", "Admin"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, roles);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerRole.setAdapter(adapter);

        // Bouton S'inscrire
        registerBtn.setOnClickListener(v -> {
            String email = emailInput.getText().toString().trim();
            String password = passwordInput.getText().toString().trim();
            String confirmPassword = confirmPasswordInput.getText().toString().trim();
            String role = spinnerRole.getSelectedItem().toString();

            // Prevent users from self-registering as Admin
            if (role.equalsIgnoreCase("Admin")) {
                Toast.makeText(this, "La création de compte Admin n'est pas autorisée via l'inscription.", Toast.LENGTH_LONG).show();
                return;
            }

            if(email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
                Toast.makeText(this, "Remplissez tous les champs", Toast.LENGTH_SHORT).show();
                return;
            }

            if(!password.equals(confirmPassword)) {
                Toast.makeText(this, "Les mots de passe ne correspondent pas", Toast.LENGTH_SHORT).show();
                return;
            }

            boolean success = db.insertUser(email, password, role);
            if(success) {
                Toast.makeText(this, "Inscription réussie ✅", Toast.LENGTH_SHORT).show();
                emailInput.setText("");
                passwordInput.setText("");
                confirmPasswordInput.setText("");
            } else {
                Toast.makeText(this, "Email déjà existant ❌", Toast.LENGTH_SHORT).show();
            }
        });

        // Aller à Login
        TextView goToLogin = findViewById(R.id.goToLogin);
        goToLogin.setOnClickListener(v -> finish()); // retourne à l'écran login
    }
}

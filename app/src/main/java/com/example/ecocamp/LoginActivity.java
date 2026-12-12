package com.example.ecocamp;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import com.google.android.material.textfield.TextInputEditText;
import android.widget.Toast;

public class LoginActivity extends AppCompatActivity {

    TextInputEditText emailInput, passwordInput;
    Button loginBtn;
    TextView goToRegister;
    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        emailInput = findViewById(R.id.editEmail);
        passwordInput = findViewById(R.id.editPassword);
        loginBtn = findViewById(R.id.btnLogin);
        goToRegister = findViewById(R.id.txtGoToRegister);
        db = new DatabaseHelper(this);

        loginBtn.setOnClickListener(v -> handleLogin());

        goToRegister.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
        });
    }

    private void handleLogin() {
        String email = emailInput.getText().toString().trim();
        String password = passwordInput.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Remplissez tous les champs", Toast.LENGTH_SHORT).show();
            return;
        }

        // -------- ADMIN HARD-CODÉ (pas de face scan) --------
        if (email.equalsIgnoreCase("admin@gmail.com") && password.equals("admin123")) {
            saveEmail(email);
            Intent intent = new Intent(LoginActivity.this, DashboardAdminActivity.class);
            startActivity(intent);
            finish();
            return;
        }

        // -------- AUTHENTIFICATION BD --------
        if (db.checkUser(email, password)) {

            saveEmail(email);
            String role = db.getUserRole(email, password);

            if (role.equalsIgnoreCase("Admin")) {
                // Admin depuis la base de données
                Intent intent = new Intent(LoginActivity.this, DashboardAdminActivity.class);
                intent.putExtra("userEmail", email);
                startActivity(intent);
                finish();

            } else {
                // Utilisateur normal
                Intent intent = new Intent(LoginActivity.this, DashboardActivity.class);
                intent.putExtra("userEmail", email);
                startActivity(intent);
                finish();
            }

        } else {
            Toast.makeText(this, "Email ou mot de passe incorrect ❌", Toast.LENGTH_SHORT).show();
        }
    }

    private void saveEmail(String email) {
        SharedPreferences prefs = getSharedPreferences("ecocampPrefs", MODE_PRIVATE);
        prefs.edit().putString("userEmail", email).apply();
    }
}

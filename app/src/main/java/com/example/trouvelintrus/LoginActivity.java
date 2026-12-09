/*
 * Projet : Trouve l'intrus
 * Fichier : LoginActivity.java
 * Description : Écran de connexion (pseudo et mot de passe, validation des champs)
 * Responsable(s) :
 * - ELOUAZZANI Aya
 */

package com.example.trouvelintrus;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

public class LoginActivity extends AppCompatActivity {

    // Clé utilisée pour transmettre le pseudo aux autres écrans (putExtra / getStringExtra)
    public static final String EXTRA_PSEUDO = "EXTRA_PSEUDO";

    // TP1 : comptes fictifs écrits dans le code (la base SQLite les remplacera au TP2)
    private static final String[] PSEUDOS_FICTIFS = {"aya", "nada", "sara", "fatima"};
    private static final String MOT_DE_PASSE_FICTIF = "1234";

    private EditText etPseudo;
    private EditText etPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_login);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        etPseudo = findViewById(R.id.etPseudo);
        etPassword = findViewById(R.id.etPassword);
        Button btnLogin = findViewById(R.id.btnLogin);
        Button btnGuest = findViewById(R.id.btnGuest);

        btnLogin.setOnClickListener(v -> seConnecter());
        btnGuest.setOnClickListener(v -> ouvrirMenu(getString(R.string.login_guest_name)));
    }

    // Vérifie les champs saisis, puis ouvre le menu principal si tout est valide
    private void seConnecter() {
        String pseudo = etPseudo.getText().toString().trim();
        String motDePasse = etPassword.getText().toString().trim();

        if (TextUtils.isEmpty(pseudo)) {
            etPseudo.setError(getString(R.string.login_error_pseudo));
            etPseudo.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(motDePasse)) {
            etPassword.setError(getString(R.string.login_error_password));
            etPassword.requestFocus();
            return;
        }

        if (compteExiste(pseudo, motDePasse)) {
            ouvrirMenu(pseudo);
        } else {
            Toast.makeText(this, R.string.login_error_invalid, Toast.LENGTH_SHORT).show();
        }
    }

    private boolean compteExiste(String pseudo, String motDePasse) {
        for (String p : PSEUDOS_FICTIFS) {
            if (p.equalsIgnoreCase(pseudo) && MOT_DE_PASSE_FICTIF.equals(motDePasse)) {
                return true;
            }
        }
        return false;
    }

    // Navigation vers le menu principal avec un Intent explicite + transmission du pseudo
    private void ouvrirMenu(String pseudo) {
        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
        intent.putExtra(EXTRA_PSEUDO, pseudo);
        startActivity(intent);
        finish(); // on ferme la connexion : le bouton retour du menu quitte l'app
    }
}

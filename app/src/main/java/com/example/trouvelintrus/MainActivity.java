/*
 * Projet : Trouve l'intrus
 * Fichier : MainActivity.java
 * Description : Menu principal (choix du mode de jeu, accès aux paquets et aux statistiques)
 * Responsable(s) :
 * - ELOUAZZANI Aya
 */

package com.example.trouvelintrus;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.appbar.MaterialToolbar;

public class MainActivity extends AppCompatActivity {

    private String pseudo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Toolbar utilisée comme ActionBar (affiche le titre et le menu d'options)
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // Récupération du pseudo envoyé par LoginActivity
        pseudo = getIntent().getStringExtra(LoginActivity.EXTRA_PSEUDO);
        if (pseudo == null) {
            pseudo = getString(R.string.login_guest_name);
        }
        TextView tvWelcome = findViewById(R.id.tvWelcome);
        tvWelcome.setText(getString(R.string.main_welcome, pseudo));

        // Navigation vers les autres écrans
        findViewById(R.id.btnPlayLocal).setOnClickListener(v -> ouvrir(GameSetupActivity.class));
        findViewById(R.id.btnMultiplayer).setOnClickListener(v -> ouvrir(LobbyActivity.class));
        findViewById(R.id.btnDecks).setOnClickListener(v -> ouvrir(DecksActivity.class));
        findViewById(R.id.btnStats).setOnClickListener(v -> ouvrir(StatsActivity.class));
    }

    // Ouvre un écran avec un Intent explicite et lui transmet le pseudo
    private void ouvrir(Class<?> destination) {
        Intent intent = new Intent(MainActivity.this, destination);
        intent.putExtra(LoginActivity.EXTRA_PSEUDO, pseudo);
        startActivity(intent);
    }

    // ----- Menu d'options -----

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_about) {
            afficherAPropos();
            return true;
        } else if (id == R.id.action_logout) {
            confirmerDeconnexion();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    // ----- Boîtes de dialogue -----

    private void afficherAPropos() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.main_about_title)
                .setMessage(R.string.main_about_message)
                .setPositiveButton(R.string.main_ok, null)
                .show();
    }

    // AlertDialog de confirmation avant de se déconnecter
    private void confirmerDeconnexion() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.main_logout_title)
                .setMessage(R.string.main_logout_message)
                .setPositiveButton(R.string.main_logout_yes, (dialog, which) -> {
                    Intent intent = new Intent(MainActivity.this, LoginActivity.class);
                    // On vide l'historique : impossible de revenir au menu avec "retour"
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                })
                .setNegativeButton(R.string.main_logout_no, null)
                .show();
    }
}

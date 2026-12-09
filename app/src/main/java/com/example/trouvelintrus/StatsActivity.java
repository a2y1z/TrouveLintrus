/*
 * Projet : Trouve l'intrus
 * Fichier : StatsActivity.java
 * Description : Statistiques et classement des joueurs
 * Responsable(s) :
 * - ELOUAZZANI Aya
 */

package com.example.trouvelintrus;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.appbar.MaterialToolbar;

import java.util.ArrayList;
import java.util.Collections;

public class StatsActivity extends AppCompatActivity {

    // Un joueur et ses statistiques (données fictives pour le TP1)
    private static class Joueur {
        final String nom;
        final int parties;
        final int victoires;

        Joueur(String nom, int parties, int victoires) {
            this.nom = nom;
            this.parties = parties;
            this.victoires = victoires;
        }

        int tauxReussite() {
            return parties == 0 ? 0 : victoires * 100 / parties;
        }
    }

    private final ArrayList<Joueur> joueurs = new ArrayList<>();
    private final ArrayList<String> lignes = new ArrayList<>();
    private ArrayAdapter<String> adapter;
    private TextView tvDetail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_stats);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Toolbar avec flèche de retour
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        tvDetail = findViewById(R.id.tvDetail);

        // 1. Données fictives initialisées dans le code
        joueurs.add(new Joueur("Aya", 12, 8));
        joueurs.add(new Joueur("Nada", 10, 5));
        joueurs.add(new Joueur("Sara", 14, 9));
        joueurs.add(new Joueur("Fatima", 9, 6));
        joueurs.add(new Joueur("Youssef", 7, 2));
        joueurs.add(new Joueur("Imane", 11, 4));

        // 2. ListView + ArrayAdapter
        ListView lvPlayers = findViewById(R.id.lvPlayers);
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, lignes);
        lvPlayers.setAdapter(adapter);

        // 3. Sélection d'un élément : affichage de ses informations
        lvPlayers.setOnItemClickListener((parent, view, position, id) -> {
            Joueur j = joueurs.get(position);
            tvDetail.setText(getString(R.string.stats_detail,
                    j.nom, j.parties, j.victoires, j.tauxReussite()));
        });

        // 4. Spinner de tri : la liste est actualisée après chaque changement
        Spinner spSort = findViewById(R.id.spSort);
        ArrayAdapter<CharSequence> sortAdapter = ArrayAdapter.createFromResource(
                this, R.array.stats_sort_options, android.R.layout.simple_spinner_item);
        sortAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spSort.setAdapter(sortAdapter);
        spSort.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                trierEtActualiser(position);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    // position 0 = par victoires, 1 = par nom
    private void trierEtActualiser(int critere) {
        if (critere == 0) {
            Collections.sort(joueurs, (a, b) -> b.victoires - a.victoires);
        } else {
            Collections.sort(joueurs, (a, b) -> a.nom.compareToIgnoreCase(b.nom));
        }
        lignes.clear();
        for (Joueur j : joueurs) {
            lignes.add(getString(R.string.stats_item, j.nom, j.victoires));
        }
        adapter.notifyDataSetChanged(); // actualisation de l'affichage
        tvDetail.setText(R.string.stats_detail_hint);
    }

    // Flèche de retour de la Toolbar
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}

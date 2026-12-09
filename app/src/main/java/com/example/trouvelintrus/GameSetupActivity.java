/*
 * Projet : Trouve l'intrus
 * Fichier : GameSetupActivity.java
 * Description : Configuration d'une partie (joueurs, paquet, nombre d'intrus)
 * Responsable(s) :
 * - EL MERRAJI Sara
 */
package com.emsi.trouvelintrus;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class GameSetupActivity extends AppCompatActivity {

    private static final int MIN_PLAYERS = 3;
    private static final int MAX_PLAYERS = 10;
    private static final String KEY_PLAYERS = "players";

    private EditText etPlayerName;
    private TextView tvPlayersCount;
    private TextView tvDeckInfo;
    private ListView lvPlayers;
    private Spinner spDeck;
    private RadioGroup rgIntruders;
    private CheckBox cbChrono;

    private final ArrayList<String> players = new ArrayList<>();
    private ArrayAdapter<String> playersAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game_setup);

        setTitle(R.string.setup_title);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        etPlayerName = findViewById(R.id.et_player_name);
        tvPlayersCount = findViewById(R.id.tv_players_count);
        tvDeckInfo = findViewById(R.id.tv_deck_info);
        lvPlayers = findViewById(R.id.lv_players);
        spDeck = findViewById(R.id.sp_deck);
        rgIntruders = findViewById(R.id.rg_intruders);
        cbChrono = findViewById(R.id.cb_chrono);
        Button btnAdd = findViewById(R.id.btn_add_player);
        Button btnStart = findViewById(R.id.btn_start_game);

        // Restauration de la liste après rotation
        if (savedInstanceState != null) {
            ArrayList<String> saved = savedInstanceState.getStringArrayList(KEY_PLAYERS);
            if (saved != null) {
                players.addAll(saved);
            }
        }

        // ListView + ArrayAdapter : liste dynamique des joueurs
        playersAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, players);
        lvPlayers.setAdapter(playersAdapter);
        // La ListView est dans un ScrollView : on lui laisse gérer son propre défilement
        lvPlayers.setOnTouchListener((v, event) -> {
            v.getParent().requestDisallowInterceptTouchEvent(true);
            return false;
        });
        lvPlayers.setOnItemLongClickListener((parent, view, position, id) -> {
            String removed = players.remove(position);
            refreshPlayers();
            Toast.makeText(this, getString(R.string.setup_player_removed, removed), Toast.LENGTH_SHORT).show();
            return true;
        });

        // Spinner des paquets (données fictives)
        ArrayAdapter<String> decksAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, GameManager.getDeckNames());
        decksAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spDeck.setAdapter(decksAdapter);
        spDeck.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                tvDeckInfo.setText(getString(R.string.setup_deck_info, GameManager.getPairCount(position)));
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        });

        btnAdd.setOnClickListener(v -> addPlayer());
        etPlayerName.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                addPlayer();
                return true;
            }
            return false;
        });
        btnStart.setOnClickListener(v -> startGame());

        refreshPlayers();
    }

    private void addPlayer() {
        String name = etPlayerName.getText().toString().trim();
        if (name.isEmpty()) {
            etPlayerName.setError(getString(R.string.setup_err_empty_name));
            return;
        }
        if (players.size() >= MAX_PLAYERS) {
            Toast.makeText(this, getString(R.string.setup_err_max, MAX_PLAYERS), Toast.LENGTH_SHORT).show();
            return;
        }
        for (String p : players) {
            if (p.equalsIgnoreCase(name)) {
                etPlayerName.setError(getString(R.string.setup_err_duplicate));
                return;
            }
        }
        players.add(name);
        etPlayerName.setText("");
        refreshPlayers();
    }

    /** Actualise l'affichage après toute modification de la liste. */
    private void refreshPlayers() {
        playersAdapter.notifyDataSetChanged();
        tvPlayersCount.setText(getString(R.string.setup_players_count, players.size(), MAX_PLAYERS));
    }

    private void startGame() {
        if (players.size() < MIN_PLAYERS) {
            Toast.makeText(this, getString(R.string.setup_err_min, MIN_PLAYERS), Toast.LENGTH_SHORT).show();
            return;
        }
        int nbIntruders = (rgIntruders.getCheckedRadioButtonId() == R.id.rb_intruders_2) ? 2 : 1;
        if (nbIntruders == 2 && players.size() < 5) {
            Toast.makeText(this, R.string.setup_err_two_intruders, Toast.LENGTH_SHORT).show();
            return;
        }
        int deckIndex = spDeck.getSelectedItemPosition();

        GameManager.getInstance().startGame(players, deckIndex, nbIntruders, cbChrono.isChecked());

        // Transmission de données entre activités avec putExtra
        Intent intent = new Intent(this, RoleRevealActivity.class);
        intent.putExtra(GameManager.EXTRA_DECK_NAME, GameManager.getDeckNames()[deckIndex]);
        intent.putStringArrayListExtra(GameManager.EXTRA_PLAYERS, new ArrayList<>(players));
        startActivity(intent);
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putStringArrayList(KEY_PLAYERS, players);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}

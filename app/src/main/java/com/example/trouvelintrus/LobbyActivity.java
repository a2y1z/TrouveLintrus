/*
 * Projet : Trouve l'intrus
 * Fichier : LobbyActivity.java
 * Description : Salle multijoueur en réseau local (QR code, joueurs connectés)
 * Responsable(s) :
 * - HAMZAOUI Fatima
 */

package com.example.trouvelintrus;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Gravity;
import android.view.inputmethod.EditorInfo;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Locale;
import java.util.Random;

public class LobbyActivity extends AppCompatActivity {

    /** Clé de l'extra transmis à l'écran suivant : liste des pseudos (ArrayList<String>). */
    public static final String EXTRA_PLAYERS = "players";
    public static final String EXTRA_ROOM_CODE = "room_code";

    public static final int MIN_PLAYERS = 3;
    public static final int MAX_PLAYERS = 10;

    private static final String STATE_PLAYERS = "state_players";
    private static final String STATE_CODE = "state_code";

    private TextView textCode;
    private TextView textIp;
    private TextView textPlayersTitle;
    private LinearLayout playersContainer;
    private TextInputEditText editPlayer;

    private final ArrayList<String> players = new ArrayList<>();
    private String roomCode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_lobby);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        textCode = findViewById(R.id.lobby_text_code);
        textIp = findViewById(R.id.lobby_text_ip);
        textPlayersTitle = findViewById(R.id.lobby_text_players_title);
        playersContainer = findViewById(R.id.lobby_players_container);
        editPlayer = findViewById(R.id.lobby_edit_player);
        MaterialButton btnAdd = findViewById(R.id.lobby_btn_add);
        MaterialButton btnStart = findViewById(R.id.lobby_btn_start);

        if (savedInstanceState != null) {
            roomCode = savedInstanceState.getString(STATE_CODE);
            ArrayList<String> saved = savedInstanceState.getStringArrayList(STATE_PLAYERS);
            if (saved != null) {
                players.addAll(saved);
            }
        }
        if (roomCode == null) {
            roomCode = String.format(Locale.ROOT, "%04d", new Random().nextInt(10000));
        }
        if (players.isEmpty()) {
            SharedPreferences prefs = getSharedPreferences(AiImportActivity.PREFS_NAME, Context.MODE_PRIVATE);
            String host = prefs.getString("username", getString(R.string.lobby_default_host));
            players.add(host);
        }

        textCode.setText(roomCode);
        String ip = findLocalIpAddress();
        textIp.setText(ip != null ? ip : getString(R.string.lobby_ip_unknown));

        btnAdd.setOnClickListener(v -> addPlayer());
        editPlayer.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                addPlayer();
                return true;
            }
            return false;
        });
        btnStart.setOnClickListener(v -> startGame());

        refreshPlayers();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putStringArrayList(STATE_PLAYERS, players);
        outState.putString(STATE_CODE, roomCode);
    }

    // ------------------------------------------------------------------ joueurs

    private void addPlayer() {
        String name = editPlayer.getText() == null ? "" : editPlayer.getText().toString().trim();
        if (name.isEmpty()) {
            editPlayer.setError(getString(R.string.lobby_error_name));
            return;
        }
        if (players.size() >= MAX_PLAYERS) {
            Toast.makeText(this, R.string.lobby_error_max_players, Toast.LENGTH_SHORT).show();
            return;
        }
        for (String p : players) {
            if (p.equalsIgnoreCase(name)) {
                editPlayer.setError(getString(R.string.lobby_error_duplicate));
                return;
            }
        }
        players.add(name);
        editPlayer.setText("");
        refreshPlayers();
    }

    private void refreshPlayers() {
        playersContainer.removeAllViews();
        textPlayersTitle.setText(getString(R.string.lobby_players_count_format, players.size()));
        float d = getResources().getDisplayMetrics().density;

        for (int i = 0; i < players.size(); i++) {
            final String name = players.get(i);

            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(0, (int) (4 * d), 0, (int) (4 * d));

            TextView label = new TextView(this);
            label.setText(i == 0 ? getString(R.string.lobby_host_suffix, name) : name);
            label.setTextSize(17f);
            row.addView(label, new LinearLayout.LayoutParams(0,
                    LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

            if (i > 0) { // l'hôte ne peut pas être retiré
                MaterialButton remove = new MaterialButton(this, null,
                        com.google.android.material.R.attr.materialButtonOutlinedStyle);
                remove.setText(R.string.lobby_btn_remove);
                remove.setOnClickListener(v -> {
                    players.remove(name);
                    refreshPlayers();
                });
                row.addView(remove);
            }
            playersContainer.addView(row);
        }
    }

    private void startGame() {
        if (players.size() < MIN_PLAYERS) {
            Toast.makeText(this, R.string.lobby_error_min_players, Toast.LENGTH_SHORT).show();
            return;
        }
        Intent intent = new Intent(this, GameSetupActivity.class);
        intent.putStringArrayListExtra(EXTRA_PLAYERS, players);
        intent.putExtra(EXTRA_ROOM_CODE, roomCode);
        startActivity(intent);
    }

    // ------------------------------------------------------------------ réseau

    /** Adresse IPv4 locale (Wi-Fi) de l'appareil, ou null si aucune. Ne demande aucune permission. */
    private String findLocalIpAddress() {
        try {
            for (NetworkInterface ni : Collections.list(NetworkInterface.getNetworkInterfaces())) {
                if (!ni.isUp() || ni.isLoopback()) {
                    continue;
                }
                for (InetAddress addr : Collections.list(ni.getInetAddresses())) {
                    if (addr instanceof Inet4Address && !addr.isLoopbackAddress()) {
                        return addr.getHostAddress();
                    }
                }
            }
        } catch (Exception ignored) {
            // pas de réseau disponible
        }
        return null;
    }
}

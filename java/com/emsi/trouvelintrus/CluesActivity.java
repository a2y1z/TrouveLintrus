/*
 * Projet : Trouve l'intrus
 * Fichier : CluesActivity.java
 * Description : Tours d'indices avec chronomètre (cycle de vie redéfini)
 * Responsable(s) :
 * - EL MERRAJI Sara
 */
package com.emsi.trouvelintrus;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class CluesActivity extends AppCompatActivity {

    // Filtrer le Logcat avec ce tag pour suivre le cycle de vie
    private static final String TAG = "CluesLifecycle";
    private static final long TURN_DURATION_MS = 30000;
    private static final String KEY_REMAINING = "remaining_ms";

    private GameManager gm;
    private TextView tvRound;
    private TextView tvPlayer;
    private TextView tvTimer;
    private EditText etClue;
    private Button btnSubmit;
    private Button btnGoVote;
    private ListView lvClues;
    private ArrayAdapter<String> cluesAdapter;

    private CountDownTimer timer;
    private long remainingMs = TURN_DURATION_MS;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate (recréation après rotation : " + (savedInstanceState != null) + ")");

        gm = GameManager.getInstance();
        if (!gm.hasGame()) {
            finish();
            return;
        }

        setContentView(R.layout.activity_clues);
        setTitle(R.string.clues_title);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        tvRound = findViewById(R.id.tv_clues_round);
        tvPlayer = findViewById(R.id.tv_clues_player);
        tvTimer = findViewById(R.id.tv_clues_timer);
        etClue = findViewById(R.id.et_clue);
        btnSubmit = findViewById(R.id.btn_submit_clue);
        btnGoVote = findViewById(R.id.btn_go_vote);
        lvClues = findViewById(R.id.lv_clues);

        // Les indices sont conservés dans GameManager : ils survivent à la rotation
        cluesAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, gm.getClues());
        lvClues.setAdapter(cluesAdapter);

        if (savedInstanceState != null) {
            remainingMs = savedInstanceState.getLong(KEY_REMAINING, TURN_DURATION_MS);
        }

        btnSubmit.setOnClickListener(v -> onSubmitClicked());
        btnGoVote.setOnClickListener(v -> {
            Intent intent = new Intent(this, VoteActivity.class);
            intent.putExtra(GameManager.EXTRA_DECK_NAME, gm.getDeckName());
            startActivity(intent);
        });

        // Bouton retour système : confirmation avant d'abandonner la partie
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                confirmQuit();
            }
        });

        refreshTurn();
    }

    private void onSubmitClicked() {
        String clue = etClue.getText().toString().trim();
        if (clue.isEmpty()) {
            etClue.setError(getString(R.string.clues_err_empty));
            return;
        }
        submitClue(clue);
    }

    private void submitClue(String clue) {
        String player = gm.getPlayers().get(gm.getCurrentCluePlayerIndex());
        gm.addClue(getString(R.string.clues_entry, player, clue));
        cluesAdapter.notifyDataSetChanged();
        lvClues.setSelection(cluesAdapter.getCount() - 1);
        etClue.setText("");
        remainingMs = TURN_DURATION_MS;
        refreshTurn();
        startTimer();
    }

    /** Met à jour le tour, le joueur courant et l'état du bouton de vote. */
    private void refreshTurn() {
        tvRound.setText(getString(R.string.clues_round, gm.getRound()));
        tvPlayer.setText(getString(R.string.clues_turn,
                gm.getPlayers().get(gm.getCurrentCluePlayerIndex())));
        // Le vote est possible quand tout le monde a donné au moins un indice
        btnGoVote.setEnabled(gm.getClues().size() >= gm.getPlayers().size());
        updateTimerText();
    }

    private void updateTimerText() {
        if (!gm.isChronoEnabled()) {
            tvTimer.setVisibility(View.GONE);
            return;
        }
        tvTimer.setVisibility(View.VISIBLE);
        tvTimer.setText(getString(R.string.clues_timer, (int) Math.ceil(remainingMs / 1000.0)));
    }

    private void startTimer() {
        cancelTimer();
        if (!gm.isChronoEnabled()) {
            return;
        }
        timer = new CountDownTimer(remainingMs, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                remainingMs = millisUntilFinished;
                updateTimerText();
            }

            @Override
            public void onFinish() {
                // Temps écoulé : indice vide, on passe au joueur suivant
                submitClue(getString(R.string.clues_no_clue));
            }
        }.start();
    }

    private void cancelTimer() {
        if (timer != null) {
            timer.cancel();
            timer = null;
        }
    }

    private void confirmQuit() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.clues_quit_title)
                .setMessage(R.string.clues_quit_msg)
                .setPositiveButton(R.string.clues_quit_yes, (dialog, which) -> finish())
                .setNegativeButton(R.string.clues_quit_no, null)
                .show();
    }

    // ===== Cycle de vie redéfini =====

    @Override
    protected void onStart() {
        super.onStart();
        Log.d(TAG, "onStart");
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "onResume : reprise du chrono à " + remainingMs + " ms");
        startTimer();
    }

    @Override
    protected void onPause() {
        super.onPause();
        Log.d(TAG, "onPause : chrono mis en pause à " + remainingMs + " ms");
        cancelTimer();
    }

    @Override
    protected void onStop() {
        super.onStop();
        Log.d(TAG, "onStop");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "onDestroy");
        cancelTimer();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putLong(KEY_REMAINING, remainingMs);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            confirmQuit();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}

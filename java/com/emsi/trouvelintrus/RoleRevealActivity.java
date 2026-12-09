/*
 * Projet : Trouve l'intrus
 * Fichier : RoleRevealActivity.java
 * Description : Distribution secrète des notions à chaque joueur
 * Responsable(s) :
 * - EL MERRAJI Sara
 */
package com.emsi.trouvelintrus;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class RoleRevealActivity extends AppCompatActivity {

    private static final String KEY_REVEALED = "revealed";

    private GameManager gm;
    private TextView tvDeck;
    private TextView tvPlayer;
    private TextView tvProgress;
    private TextView tvNotion;
    private TextView tvCardHidden;
    private LinearLayout llCardRevealed;
    private FrameLayout flCard;
    private Button btnNext;

    private boolean revealed = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        gm = GameManager.getInstance();
        if (!gm.hasGame()) {   // aucune partie configurée : retour à l'écran précédent
            finish();
            return;
        }

        setContentView(R.layout.activity_role_reveal);
        setTitle(R.string.reveal_title);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        tvDeck = findViewById(R.id.tv_reveal_deck);
        tvPlayer = findViewById(R.id.tv_reveal_player);
        tvProgress = findViewById(R.id.tv_reveal_progress);
        tvNotion = findViewById(R.id.tv_notion);
        tvCardHidden = findViewById(R.id.tv_card_hidden);
        llCardRevealed = findViewById(R.id.ll_card_revealed);
        flCard = findViewById(R.id.fl_card);
        btnNext = findViewById(R.id.btn_reveal_next);

        // Donnée reçue via getStringExtra
        String deck = getIntent().getStringExtra(GameManager.EXTRA_DECK_NAME);
        tvDeck.setText(getString(R.string.reveal_deck, deck != null ? deck : gm.getDeckName()));

        if (savedInstanceState != null) {
            revealed = savedInstanceState.getBoolean(KEY_REVEALED, false);
        }

        flCard.setOnClickListener(v -> revealNotion());
        btnNext.setOnClickListener(v -> nextPlayer());

        showCurrentPlayer();
    }

    private void showCurrentPlayer() {
        int index = gm.getRevealIndex();
        int total = gm.getPlayers().size();
        tvPlayer.setText(gm.getPlayers().get(index));
        tvProgress.setText(getString(R.string.reveal_progress, index + 1, total));
        btnNext.setText(index == total - 1 ? R.string.reveal_hide_start : R.string.reveal_hide_next);
        applyRevealState();
    }

    private void applyRevealState() {
        if (revealed) {
            tvNotion.setText(gm.getNotionFor(gm.getRevealIndex()));
            tvCardHidden.setVisibility(View.GONE);
            llCardRevealed.setVisibility(View.VISIBLE);
        } else {
            tvCardHidden.setVisibility(View.VISIBLE);
            llCardRevealed.setVisibility(View.GONE);
        }
        btnNext.setEnabled(revealed);
    }

    private void revealNotion() {
        revealed = true;
        applyRevealState();
    }

    private void nextPlayer() {
        if (!revealed) {
            Toast.makeText(this, R.string.reveal_see_first, Toast.LENGTH_SHORT).show();
            return;
        }
        revealed = false;
        gm.advanceReveal();
        if (gm.getRevealIndex() >= gm.getPlayers().size()) {
            // Tous les joueurs ont vu leur notion : on passe aux indices
            Intent intent = new Intent(this, CluesActivity.class);
            intent.putExtra(GameManager.EXTRA_DECK_NAME, gm.getDeckName());
            startActivity(intent);
            finish();
        } else {
            showCurrentPlayer();
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putBoolean(KEY_REVEALED, revealed);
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

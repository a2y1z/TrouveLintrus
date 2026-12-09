/*
 * Projet : Trouve l'intrus
 * Fichier : VoteActivity.java
 * Description : Vote pour éliminer le joueur soupçonné d'être l'intrus
 * Responsable(s) :
 * - EL MERRAJI Sara
 */
package com.emsi.trouvelintrus;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.AbsListView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class VoteActivity extends AppCompatActivity {

    private static final String KEY_SELECTED = "selected";

    private GameManager gm;
    private ListView lvPlayers;
    private TextView tvSelected;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        gm = GameManager.getInstance();
        if (!gm.hasGame()) {
            finish();
            return;
        }

        setContentView(R.layout.activity_vote);
        setTitle(R.string.vote_title);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        lvPlayers = findViewById(R.id.lv_vote_players);
        tvSelected = findViewById(R.id.tv_vote_selected);
        Button btnVote = findViewById(R.id.btn_vote);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_single_choice, gm.getPlayers());
        lvPlayers.setAdapter(adapter);
        lvPlayers.setChoiceMode(AbsListView.CHOICE_MODE_SINGLE);

        lvPlayers.setOnItemClickListener((parent, view, position, id) -> showSelection(position));
        btnVote.setOnClickListener(v -> onVoteClicked());

        // Restauration de la sélection après rotation
        int selected = ListView.INVALID_POSITION;
        if (savedInstanceState != null) {
            selected = savedInstanceState.getInt(KEY_SELECTED, ListView.INVALID_POSITION);
        }
        if (selected != ListView.INVALID_POSITION) {
            lvPlayers.setItemChecked(selected, true);
        }
        showSelection(selected);
    }

    private void showSelection(int position) {
        if (position == ListView.INVALID_POSITION) {
            tvSelected.setText(R.string.vote_none);
        } else {
            tvSelected.setText(getString(R.string.vote_selected, gm.getPlayers().get(position)));
        }
    }

    private void onVoteClicked() {
        int position = lvPlayers.getCheckedItemPosition();
        if (position == ListView.INVALID_POSITION) {
            Toast.makeText(this, R.string.vote_err_none, Toast.LENGTH_SHORT).show();
            return;
        }
        String name = gm.getPlayers().get(position);
        new AlertDialog.Builder(this)
                .setTitle(R.string.vote_confirm_title)
                .setMessage(getString(R.string.vote_confirm_msg, name))
                .setPositiveButton(R.string.vote_yes, (dialog, which) -> finishVote(position))
                .setNegativeButton(R.string.vote_no, null)
                .show();
    }

    private void finishVote(int position) {
        boolean civilsWin = gm.isIntruder(position);

        // Données transmises à ResultActivity avec putExtra
        Intent intent = new Intent(this, ResultActivity.class);
        intent.putExtra(GameManager.EXTRA_ELIMINATED, gm.getPlayers().get(position));
        intent.putExtra(GameManager.EXTRA_CIVILS_WIN, civilsWin);
        intent.putExtra(GameManager.EXTRA_WINNER,
                getString(civilsWin ? R.string.vote_winner_civils : R.string.vote_winner_intruders));
        intent.putExtra(GameManager.EXTRA_INTRUDERS, gm.getIntruderNames());
        intent.putExtra(GameManager.EXTRA_NOTION_CIVIL, gm.getNotionCivil());
        intent.putExtra(GameManager.EXTRA_NOTION_INTRUS, gm.getNotionIntrus());
        intent.putExtra(GameManager.EXTRA_DECK_NAME, gm.getDeckName());
        startActivity(intent);
        finish();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(KEY_SELECTED, lvPlayers.getCheckedItemPosition());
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

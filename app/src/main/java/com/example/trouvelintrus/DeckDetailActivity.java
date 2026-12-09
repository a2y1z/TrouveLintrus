/*
 * Projet : Trouve l'intrus
 * Fichier : DeckDetailActivity.java
 * Description : Détail d'un paquet : affichage et gestion de ses paires de notions
 * Responsable(s) :
 * - ABOULHASSANE Nada
 */
package com.example.trouvelintrus;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;

import java.util.ArrayList;

public class DeckDetailActivity extends BaseActivity {

    private Deck deck;
    private final ArrayList<String> display = new ArrayList<>();
    private ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        int idx = getIntent().getIntExtra("deckIndex", -1);
        String name = getIntent().getStringExtra("deckName");
        if (idx < 0 || idx >= DataStore.decks.size()) {
            finish();
            return;
        }
        deck = DataStore.decks.get(idx);

        setContentView(R.layout.activity_deck_detail);
        setupBar(name, true);

        ((TextView) findViewById(R.id.tvDeckTitle)).setText(getString(R.string.detail_title, name));
        TextView tvInfo = findViewById(R.id.tvInfo);
        ListView lvPairs = findViewById(R.id.lvPairs);

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, display);
        lvPairs.setAdapter(adapter);
        refresh();

        lvPairs.setOnItemClickListener((parent, view, pos, id) -> {
            String[] pr = deck.pairs.get(pos);
            tvInfo.setText(getString(R.string.detail_info, pr[0], pr[1], pr[2]));
        });

        lvPairs.setOnItemLongClickListener((parent, view, pos, id) -> {
            new AlertDialog.Builder(this)
                    .setMessage(R.string.pair_delete_msg)
                    .setPositiveButton(R.string.yes, (d, w) -> {
                        deck.pairs.remove(pos);
                        refresh();
                        tvInfo.setText(R.string.detail_select);
                    })
                    .setNegativeButton(R.string.no, null)
                    .show();
            return true;
        });

        findViewById(R.id.btnAddPair).setOnClickListener(v -> addPairDialog());
        findViewById(R.id.btnBackDecks).setOnClickListener(v -> finish());
    }

    private void refresh() {
        display.clear();
        for (String[] pr : deck.pairs) {
            display.add(pr[0] + "  <->  " + pr[1]);
        }
        adapter.notifyDataSetChanged();
    }

    private void addPairDialog() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (20 * getResources().getDisplayMetrics().density);
        box.setPadding(pad, pad / 2, pad, 0);
        EditText a = new EditText(this);
        a.setHint(R.string.pair_hint_a);
        EditText b = new EditText(this);
        b.setHint(R.string.pair_hint_b);
        EditText n = new EditText(this);
        n.setHint(R.string.pair_hint_note);
        box.addView(a);
        box.addView(b);
        box.addView(n);

        new AlertDialog.Builder(this)
                .setTitle(R.string.pair_add_title)
                .setView(box)
                .setPositiveButton(R.string.ok, (d, w) -> {
                    String sa = a.getText().toString().trim();
                    String sb = b.getText().toString().trim();
                    String sn = n.getText().toString().trim();
                    if (sa.isEmpty() || sb.isEmpty() || sn.isEmpty()) {
                        toast(R.string.pair_incomplete);
                        return;
                    }
                    deck.add(sa, sb, sn);
                    refresh();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
}

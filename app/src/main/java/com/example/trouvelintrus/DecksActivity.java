/*
 * Projet : Trouve l'intrus
 * Fichier : DecksActivity.java
 * Description : Liste des paquets de notions par matière (ajout, modification, suppression)
 * Responsable(s) :
 * - ABOULHASSANE Nada
 */
package com.example.trouvelintrus;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.PopupMenu;

import androidx.appcompat.app.AlertDialog;

public class DecksActivity extends BaseActivity {

    private ArrayAdapter<Deck> adapter;

    private interface OnName {
        void ok(String name);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_decks);
        setupBar(getString(R.string.decks_title), true);

        ListView lvDecks = findViewById(R.id.lvDecks);
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, DataStore.decks);
        lvDecks.setAdapter(adapter);

        // Clic : ouvrir le détail (transmission de données avec putExtra)
        lvDecks.setOnItemClickListener((parent, view, pos, id) -> {
            Intent i = new Intent(this, DeckDetailActivity.class);
            i.putExtra("deckIndex", pos);
            i.putExtra("deckName", DataStore.decks.get(pos).name);
            startActivity(i);
        });

        // Appui long : PopupMenu (renommer / supprimer)
        lvDecks.setOnItemLongClickListener((parent, view, pos, id) -> {
            PopupMenu pm = new PopupMenu(this, view);
            pm.getMenuInflater().inflate(R.menu.popup_deck, pm.getMenu());
            pm.setOnMenuItemClickListener(item -> {
                Deck deck = DataStore.decks.get(pos);
                if (item.getItemId() == R.id.popup_rename) {
                    askName(getString(R.string.deck_rename_title), deck.name, n -> {
                        deck.name = n;
                        adapter.notifyDataSetChanged();
                    });
                } else {
                    new AlertDialog.Builder(this)
                            .setTitle(R.string.deck_delete_title)
                            .setMessage(getString(R.string.deck_delete_msg, deck.name))
                            .setPositiveButton(R.string.yes, (d, w) -> {
                                DataStore.decks.remove(pos);
                                adapter.notifyDataSetChanged();
                            })
                            .setNegativeButton(R.string.no, null)
                            .show();
                }
                return true;
            });
            pm.show();
            return true;
        });

        findViewById(R.id.btnAddDeck).setOnClickListener(v ->
                askName(getString(R.string.deck_add_title), "", n -> {
                    DataStore.decks.add(new Deck(n));
                    adapter.notifyDataSetChanged();
                }));
    }

    @Override
    protected void onResume() {
        super.onResume();
        adapter.notifyDataSetChanged();   // met à jour le nombre de paires
    }

    private void askName(String title, String initial, OnName callback) {
        EditText et = new EditText(this);
        et.setHint(R.string.deck_name_hint);
        et.setText(initial);
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setView(et)
                .setPositiveButton(R.string.ok, (d, w) -> {
                    String n = et.getText().toString().trim();
                    if (n.isEmpty()) {
                        toast(R.string.deck_empty_name);
                    } else {
                        callback.ok(n);
                    }
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
}

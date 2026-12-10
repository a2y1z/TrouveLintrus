/*
 * Projet : Trouve l'intrus
 * Fichier : ResultActivity.java
 * Description : Résultat de la manche et fiche de révision des deux notions
 * Responsable(s) :
 * - HAMZAOUI Fatima
 */

package com.example.trouvelintrus;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;

public class ResultActivity extends AppCompatActivity {

    /** Extras attendus (envoyés par VoteActivity). Tous optionnels : des valeurs de démo sont utilisées sinon. */
    public static final String EXTRA_CIVILS_WIN = "civils_win";        // boolean
    public static final String EXTRA_INTRUDER_NAME = "intruder_name";  // String
    public static final String EXTRA_CIVIL_NOTION = "civil_notion";    // String
    public static final String EXTRA_CIVIL_DEF = "civil_def";          // String
    public static final String EXTRA_INTRUS_NOTION = "intrus_notion";  // String
    public static final String EXTRA_INTRUS_DEF = "intrus_def";        // String

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_result);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Intent in = getIntent();
        boolean civilsWin = in.getBooleanExtra(EXTRA_CIVILS_WIN, true);
        String intruder = valueOr(in.getStringExtra(EXTRA_INTRUDER_NAME), R.string.result_demo_intruder);
        final String civilNotion = valueOr(in.getStringExtra(EXTRA_CIVIL_NOTION), R.string.result_demo_civil_notion);
        final String intrusNotion = valueOr(in.getStringExtra(EXTRA_INTRUS_NOTION), R.string.result_demo_intrus_notion);

        // Si aucune notion n'est fournie, on affiche la définition de démo ; sinon la définition reçue (ou un texte par défaut).
        boolean demo = in.getStringExtra(EXTRA_CIVIL_NOTION) == null;
        final String civilDef = demo
                ? getString(R.string.result_demo_civil_def)
                : valueOr(in.getStringExtra(EXTRA_CIVIL_DEF), R.string.result_no_definition);
        final String intrusDef = demo
                ? getString(R.string.result_demo_intrus_def)
                : valueOr(in.getStringExtra(EXTRA_INTRUS_DEF), R.string.result_no_definition);

        ((TextView) findViewById(R.id.result_text_headline)).setText(
                civilsWin ? R.string.result_win_civils : R.string.result_win_intrus);
        ((TextView) findViewById(R.id.result_text_intruder)).setText(
                getString(R.string.result_intruder_format, intruder));
        ((TextView) findViewById(R.id.result_text_civil_notion)).setText(civilNotion);
        ((TextView) findViewById(R.id.result_text_civil_def)).setText(civilDef);
        ((TextView) findViewById(R.id.result_text_intrus_notion)).setText(intrusNotion);
        ((TextView) findViewById(R.id.result_text_intrus_def)).setText(intrusDef);

        MaterialButton btnShare = findViewById(R.id.result_btn_share);
        MaterialButton btnReplay = findViewById(R.id.result_btn_replay);
        MaterialButton btnMenu = findViewById(R.id.result_btn_menu);

        btnShare.setOnClickListener(v -> {
            Intent send = new Intent(Intent.ACTION_SEND);
            send.setType("text/plain");
            send.putExtra(Intent.EXTRA_TEXT, getString(R.string.result_share_format,
                    civilNotion, civilDef, intrusNotion, intrusDef));
            startActivity(Intent.createChooser(send, getString(R.string.result_share_chooser)));
        });

        btnReplay.setOnClickListener(v -> {
            Intent i = new Intent(this, GameSetupActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(i);
            finish();
        });

        btnMenu.setOnClickListener(v -> {
            Intent i = new Intent(this, MainActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(i);
            finish();
        });
    }

    private String valueOr(String value, int fallbackRes) {
        return (value == null || value.trim().isEmpty()) ? getString(fallbackRes) : value;
    }
}

/*
 * Projet : Trouve l'intrus
 * Fichier : AiImportActivity.java
 * Description : Import d'un cours et génération de paires de notions par IA
 * Responsable(s) :
 * - HAMZAOUI Fatima
 */

package com.example.trouvelintrus;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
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
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class AiImportActivity extends AppCompatActivity {

    /** Fichier de préférences partagé et clé où les paires générées sont enregistrées (une paire par ligne : "A|B"). */
    public static final String PREFS_NAME = "trouvelintrus_prefs";
    public static final String KEY_AI_PAIRS = "ai_pairs";

    private static final String STATE_PAIRS = "state_pairs";

    private static final Set<String> STOP_WORDS = new HashSet<>(Arrays.asList(
            "alors", "aussi", "avoir", "avec", "cette", "comme", "dans", "donc", "elle", "entre",
            "être", "faire", "leur", "leurs", "mais", "même", "nous", "pour", "plus", "sont",
            "sous", "tout", "tous", "très", "vous", "dont", "ainsi", "chaque", "cela", "ceci",
            "peut", "peuvent", "permet", "selon", "sans", "ensuite", "lorsque", "quand", "dans"));

    private TextInputLayout inputLayout;
    private TextInputEditText editCourse;
    private LinearLayout resultBox;
    private LinearLayout pairsContainer;
    private TextView textCount;
    private MaterialButton btnSave;

    /** Paires courantes : chaque élément = {notionA, notionB}. */
    private final List<String[]> pairs = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_ai_import);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        inputLayout = findViewById(R.id.aiimport_input_layout);
        editCourse = findViewById(R.id.aiimport_edit_course);
        resultBox = findViewById(R.id.aiimport_result_box);
        pairsContainer = findViewById(R.id.aiimport_pairs_container);
        textCount = findViewById(R.id.aiimport_text_count);
        btnSave = findViewById(R.id.aiimport_btn_save);
        MaterialButton btnGenerate = findViewById(R.id.aiimport_btn_generate);
        MaterialButton btnClear = findViewById(R.id.aiimport_btn_clear);

        btnGenerate.setOnClickListener(v -> onGenerate());
        btnClear.setOnClickListener(v -> onClear());
        btnSave.setOnClickListener(v -> onSave());

        // Restauration après rotation
        if (savedInstanceState != null) {
            ArrayList<String> saved = savedInstanceState.getStringArrayList(STATE_PAIRS);
            if (saved != null) {
                for (String line : saved) {
                    String[] p = line.split("\\|", 2);
                    if (p.length == 2) {
                        pairs.add(p);
                    }
                }
                showPairs();
            }
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putStringArrayList(STATE_PAIRS, serializePairs());
    }

    // ------------------------------------------------------------------ actions

    private void onGenerate() {
        String text = editCourse.getText() == null ? "" : editCourse.getText().toString().trim();
        inputLayout.setError(null);

        if (text.isEmpty()) {
            inputLayout.setError(getString(R.string.aiimport_error_empty));
            return;
        }

        List<String> notions = extractNotions(text);
        if (notions.size() < 2) {
            inputLayout.setError(getString(R.string.aiimport_error_short));
            return;
        }

        pairs.clear();
        for (int i = 0; i + 1 < notions.size(); i += 2) {
            pairs.add(new String[]{notions.get(i), notions.get(i + 1)});
        }
        showPairs();
    }

    private void onClear() {
        editCourse.setText("");
        inputLayout.setError(null);
        pairs.clear();
        showPairs();
    }

    private void onSave() {
        if (pairs.isEmpty()) {
            Toast.makeText(this, R.string.aiimport_nothing_to_save, Toast.LENGTH_SHORT).show();
            return;
        }
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        StringBuilder sb = new StringBuilder();
        for (String line : serializePairs()) {
            sb.append(line).append('\n');
        }
        prefs.edit().putString(KEY_AI_PAIRS, sb.toString()).apply();
        Toast.makeText(this, getString(R.string.aiimport_saved_format, pairs.size()),
                Toast.LENGTH_SHORT).show();
    }

    // ------------------------------------------------------------------ affichage

    private void showPairs() {
        pairsContainer.removeAllViews();
        if (pairs.isEmpty()) {
            resultBox.setVisibility(View.GONE);
            return;
        }
        resultBox.setVisibility(View.VISIBLE);
        textCount.setText(getString(R.string.aiimport_count_format, pairs.size()));
        for (int i = 0; i < pairs.size(); i++) {
            TextView row = new TextView(this);
            row.setText(getString(R.string.aiimport_pair_format, i + 1, pairs.get(i)[0], pairs.get(i)[1]));
            row.setTextSize(16f);
            int pad = (int) (8 * getResources().getDisplayMetrics().density);
            row.setPadding(0, pad, 0, pad);
            pairsContainer.addView(row);
        }
    }

    private ArrayList<String> serializePairs() {
        ArrayList<String> out = new ArrayList<>();
        for (String[] p : pairs) {
            out.add(p[0] + "|" + p[1]);
        }
        return out;
    }

    // ------------------------------------------------------------------ extraction des notions

    /**
     * Extraction locale des notions du cours (sans appel réseau) :
     * 1) termes définis ("Terme : définition", "Terme est ...") ;
     * 2) à défaut, mots les plus fréquents du texte.
     */
    static List<String> extractNotions(String text) {
        Map<String, String> found = new LinkedHashMap<>(); // clé minuscule -> forme d'origine
        Pattern isPattern = Pattern.compile(
                "^(.{3,40}?)\\s+(?:est|sont|désigne|designe|correspond|représente)\\b",
                Pattern.CASE_INSENSITIVE);

        for (String raw : text.split("[\\n\\r.;]+")) {
            String line = raw.trim().replaceFirst("^[-•*\\d.)\\s]+", "");
            if (line.length() < 3) {
                continue;
            }
            String term = null;
            int colon = line.indexOf(':');
            if (colon >= 3 && colon <= 40) {
                term = line.substring(0, colon);
            } else {
                Matcher m = isPattern.matcher(line);
                if (m.find()) {
                    term = m.group(1);
                }
            }
            if (term != null) {
                term = cleanTerm(term);
                if (!term.isEmpty()) {
                    found.putIfAbsent(term.toLowerCase(Locale.ROOT), term);
                }
            }
        }

        // Repli : mots les plus fréquents
        if (found.size() < 2) {
            Map<String, Integer> freq = new LinkedHashMap<>();
            for (String w : text.split("[^\\p{L}\\p{N}-]+")) {
                String lw = w.toLowerCase(Locale.ROOT);
                if (lw.length() >= 6 && !STOP_WORDS.contains(lw)) {
                    Integer c = freq.get(lw);
                    freq.put(lw, c == null ? 1 : c + 1);
                }
            }
            List<Map.Entry<String, Integer>> entries = new ArrayList<>(freq.entrySet());
            entries.sort((a, b) -> b.getValue() - a.getValue());
            for (Map.Entry<String, Integer> e : entries) {
                if (found.size() >= 8) {
                    break;
                }
                String w = e.getKey();
                found.putIfAbsent(w, Character.toUpperCase(w.charAt(0)) + w.substring(1));
            }
        }

        List<String> result = new ArrayList<>(found.values());
        return result.size() > 20 ? result.subList(0, 20) : result;
    }

    private static String cleanTerm(String s) {
        String t = s.trim().replaceAll("^(le|la|les|l'|un|une|des)\\s+", "")
                .replaceAll("[\"«»()]", "").trim();
        if (t.isEmpty()) {
            return t;
        }
        return Character.toUpperCase(t.charAt(0)) + t.substring(1);
    }
}

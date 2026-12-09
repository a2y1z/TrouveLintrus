/*
 * Projet : Trouve l'intrus
 * Fichier : GameManager.java
 * Description : Logique du jeu (état de la partie, tirage des rôles, données fictives des paquets)
 * Responsable(s) :
 * - EL MERRAJI Sara
 */
package com.emsi.trouvelintrus;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Garde l'état de la partie en cours (singleton) pour le partager entre
 * GameSetupActivity -> RoleRevealActivity -> CluesActivity -> VoteActivity.
 * Les données des paquets sont fictives (TP1) : elles seront remplacées par SQLite.
 */
public class GameManager {

    // Clés des putExtra / getStringExtra
    public static final String EXTRA_DECK_NAME = "deck_name";
    public static final String EXTRA_PLAYERS = "players";
    // Clés envoyées à ResultActivity (Fatima)
    public static final String EXTRA_WINNER = "winner";
    public static final String EXTRA_CIVILS_WIN = "civils_win";
    public static final String EXTRA_ELIMINATED = "eliminated";
    public static final String EXTRA_INTRUDERS = "intruders";
    public static final String EXTRA_NOTION_CIVIL = "notion_civil";
    public static final String EXTRA_NOTION_INTRUS = "notion_intrus";

    // ----- Données fictives : 4 paquets de 5 paires -----
    private static final String[] DECK_NAMES = {
            "Réseaux", "Programmation Java", "Android", "Bases de données"
    };

    private static final String[][][] DECK_PAIRS = {
            {{"TCP", "UDP"}, {"Routeur", "Switch"}, {"HTTP", "HTTPS"}, {"Adresse IP", "Adresse MAC"}, {"DNS", "DHCP"}},
            {{"Classe", "Objet"}, {"Interface", "Classe abstraite"}, {"ArrayList", "LinkedList"}, {"Pile", "File"}, {"Héritage", "Polymorphisme"}},
            {{"Activity", "Fragment"}, {"Intent explicite", "Intent implicite"}, {"ListView", "Spinner"}, {"onPause", "onStop"}, {"Toast", "AlertDialog"}},
            {{"SQL", "NoSQL"}, {"Clé primaire", "Clé étrangère"}, {"INNER JOIN", "LEFT JOIN"}, {"DELETE", "DROP"}, {"SQLite", "MySQL"}}
    };

    public static String[] getDeckNames() {
        return DECK_NAMES;
    }

    public static int getPairCount(int deckIndex) {
        return DECK_PAIRS[deckIndex].length;
    }

    // ----- Singleton -----
    private static GameManager instance;

    public static GameManager getInstance() {
        if (instance == null) {
            instance = new GameManager();
        }
        return instance;
    }

    private GameManager() { }

    // ----- État de la partie -----
    private final Random random = new Random();
    private final ArrayList<String> players = new ArrayList<>();
    private final ArrayList<Integer> intruderIndexes = new ArrayList<>();
    private final ArrayList<String> clues = new ArrayList<>();
    private String deckName = "";
    private String notionCivil = "";
    private String notionIntrus = "";
    private boolean chronoEnabled = false;
    private int revealIndex = 0;

    /** Prépare une nouvelle partie : tire une paire et choisit les intrus au hasard. */
    public void startGame(List<String> playerNames, int deckIndex, int nbIntruders, boolean chrono) {
        players.clear();
        players.addAll(playerNames);
        clues.clear();
        intruderIndexes.clear();
        revealIndex = 0;
        chronoEnabled = chrono;
        deckName = DECK_NAMES[deckIndex];

        String[][] pairs = DECK_PAIRS[deckIndex];
        String[] pair = pairs[random.nextInt(pairs.length)];
        boolean swap = random.nextBoolean();
        notionCivil = swap ? pair[1] : pair[0];
        notionIntrus = swap ? pair[0] : pair[1];

        List<Integer> indexes = new ArrayList<>();
        for (int i = 0; i < players.size(); i++) {
            indexes.add(i);
        }
        Collections.shuffle(indexes, random);
        for (int i = 0; i < nbIntruders && i < indexes.size(); i++) {
            intruderIndexes.add(indexes.get(i));
        }
    }

    public boolean hasGame() {
        return !players.isEmpty();
    }

    public ArrayList<String> getPlayers() { return players; }
    public String getDeckName() { return deckName; }
    public String getNotionCivil() { return notionCivil; }
    public String getNotionIntrus() { return notionIntrus; }
    public boolean isChronoEnabled() { return chronoEnabled; }

    public boolean isIntruder(int playerIndex) {
        return intruderIndexes.contains(playerIndex);
    }

    public String getNotionFor(int playerIndex) {
        return isIntruder(playerIndex) ? notionIntrus : notionCivil;
    }

    public String getIntruderNames() {
        StringBuilder sb = new StringBuilder();
        for (int index : intruderIndexes) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(players.get(index));
        }
        return sb.toString();
    }

    // ----- Distribution des notions -----
    public int getRevealIndex() { return revealIndex; }
    public void advanceReveal() { revealIndex++; }

    // ----- Indices -----
    public ArrayList<String> getClues() { return clues; }

    public void addClue(String entry) { clues.add(entry); }

    /** Le joueur dont c'est le tour de donner un indice. */
    public int getCurrentCluePlayerIndex() {
        return players.isEmpty() ? 0 : clues.size() % players.size();
    }

    public int getRound() {
        return players.isEmpty() ? 1 : clues.size() / players.size() + 1;
    }
}

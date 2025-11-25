package com.example.projet;

import java.io.Serializable;

// La classe doit implémenter Serializable pour pouvoir être sauvegardée dans un fichier.
public class TournamentResult implements Serializable {

    // Variables pour stocker les résultats
    private int scoreX;
    private int scoreO;
    private int draws;
    private int totalGames;
    private String winner;

    // Constructeur pour initialiser l'objet avec toutes les données nécessaires
    public TournamentResult(int scoreX, int scoreO, int draws, int totalGames, String winner) {
        this.scoreX = scoreX;
        this.scoreO = scoreO;
        this.draws = draws;
        this.totalGames = totalGames;
        this.winner = winner;
    }

    // --- GETTERS ---
    // Ces méthodes permettent aux autres classes (comme MainActivity) de LIRE les valeurs privées.

    public int getScoreX() {
        return scoreX;
    }

    public int getScoreO() {
        return scoreO;
    }

    public int getDraws() {
        return draws;
    }

    public int getTotalGames() {
        return totalGames;
    }

    public String getWinner() {
        return winner;
    }
}

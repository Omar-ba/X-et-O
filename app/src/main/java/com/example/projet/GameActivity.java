package com.example.projet;

import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.io.FileOutputStream;
import java.io.ObjectOutputStream;

public class GameActivity extends AppCompatActivity {

    private final Button[][] buttons = new Button[3][3];
    private String currentPlayer;

    // Scores pour le tournoi complet
    private int scoreX = 0;
    private int scoreO = 0;
    private int draws = 0;

    // Gestion du tournoi
    private int currentGame = 1;
    private int totalGames;
    private String userSymbol;

    // Vues de l'interface
    private TextView tvRound, tvWinsX, tvWinsO, tvDraws; // MODIFIÉ : Ajout de tvDraws
    private ImageButton btnReset, btnHome;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        // Récupération des données envoyées par MainActivity
        userSymbol = getIntent().getStringExtra("symbol");
        totalGames = getIntent().getIntExtra("games", 5);
        currentPlayer = userSymbol; // Le joueur qui a choisi son symbole commence

        // Liaison des vues de l'interface utilisateur
        tvRound = findViewById(R.id.tvRound);
        tvWinsX = findViewById(R.id.tvWinsX);
        tvWinsO = findViewById(R.id.tvWinsO);
        tvDraws = findViewById(R.id.tvDraws); // MODIFIÉ : Liaison du nouveau TextView
        btnReset = findViewById(R.id.btnReset);
        btnHome = findViewById(R.id.btnHome);

        // Initialisation du plateau et des boutons
        initBoard();
        btnReset.setOnClickListener(v -> resetFullGame());
        btnHome.setOnClickListener(v -> finish());
        updateRoundAndScores();
    }

    private void initBoard() {
        int[] ids = {R.id.b00, R.id.b01, R.id.b02, R.id.b10, R.id.b11, R.id.b12, R.id.b20, R.id.b21, R.id.b22};
        int idx = 0;
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                buttons[i][j] = findViewById(ids[idx++]);
                final int finalI = i;
                final int finalJ = j;
                buttons[i][j].setOnClickListener(v -> onCellClicked(finalI, finalJ));
            }
        }
    }

    private void onCellClicked(int i, int j) {
        if (!buttons[i][j].getText().toString().isEmpty()) return;
        buttons[i][j].setText(currentPlayer);
        buttons[i][j].setEnabled(false);
        String winner = checkWinner();
        if (winner == null) {
            switchPlayer();
        } else {
            handleRoundEnd(winner);
        }
    }

    private void handleRoundEnd(String winner) {
        if (winner.equals("X")) scoreX++;
        else if (winner.equals("O")) scoreO++;
        else draws++;
        updateRoundAndScores();

        String message;
        if (winner.equals("draw")) {
            message = "Match Nul ! Personne ne gagne la manche.";
        } else {
            message = "Le joueur " + winner + " a gagné cette manche !";
        }
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();

        if (currentGame >= totalGames) {
            new android.os.Handler().postDelayed(this::finishTournament, 1500);
        } else {
            new android.os.Handler().postDelayed(() -> {
                currentGame++;
                currentPlayer = userSymbol;
                resetBoard();
                updateRoundAndScores();
            }, 1500);
        }
    }

    private String checkWinner() {
        String[][] field = new String[3][3];
        for (int i = 0; i < 3; i++) for (int j = 0; j < 3; j++) field[i][j] = buttons[i][j].getText().toString();
        for (int i = 0; i < 3; i++) {
            if (field[i][0].equals(field[i][1]) && field[i][0].equals(field[i][2]) && !field[i][0].isEmpty()) return field[i][0];
            if (field[0][i].equals(field[1][i]) && field[0][i].equals(field[2][i]) && !field[0][i].isEmpty()) return field[0][i];
        }
        if (field[0][0].equals(field[1][1]) && field[0][0].equals(field[2][2]) && !field[0][0].isEmpty()) return field[0][0];
        if (field[0][2].equals(field[1][1]) && field[0][2].equals(field[2][0]) && !field[0][2].isEmpty()) return field[0][2];
        boolean isBoardFull = true;
        for (int i = 0; i < 3; i++) { for (int j = 0; j < 3; j++) if (field[i][j].isEmpty()) { isBoardFull = false; break; } if (!isBoardFull) break; }
        if (isBoardFull) return "draw";
        return null;
    }

    private void finishTournament() {
        String finalWinner = (scoreX > scoreO) ? "X" : (scoreO > scoreX) ? "O" : "Égalité";
        TournamentResult result = new TournamentResult(scoreX, scoreO, draws, totalGames, finalWinner);
        saveResult(result);
        Toast.makeText(this, "Tournoi terminé ! Gagnant final : " + finalWinner, Toast.LENGTH_LONG).show();
        finish();
    }

    private void saveResult(TournamentResult result) {
        try {
            FileOutputStream fos = openFileOutput("last.dat", MODE_PRIVATE);
            ObjectOutputStream oos = new ObjectOutputStream(fos);
            oos.writeObject(result);
            oos.close();
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Erreur de sauvegarde du résultat.", Toast.LENGTH_SHORT).show();
        }
    }

    private void updateRoundAndScores() {
        tvRound.setText("Partie " + currentGame + " / " + totalGames);
        tvWinsX.setText("Victoires X: " + scoreX);
        tvWinsO.setText("Victoires O: " + scoreO);
        tvDraws.setText("Nuls: " + draws); // MODIFIÉ : Mise à jour du texte du compteur de nuls
    }

    private void resetBoard() {
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                buttons[i][j].setText("");
                buttons[i][j].setEnabled(true);
            }
        }
    }

    private void resetFullGame() {
        scoreX = 0;
        scoreO = 0;
        draws = 0;
        currentGame = 1;
        currentPlayer = userSymbol;
        resetBoard();
        updateRoundAndScores();
        Toast.makeText(this, "Le tournoi a été réinitialisé.", Toast.LENGTH_SHORT).show();
    }

    private void switchPlayer() {
        currentPlayer = currentPlayer.equals("X") ? "O" : "X";
    }
}

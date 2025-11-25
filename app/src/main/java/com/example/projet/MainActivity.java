package com.example.projet;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.RadioButton;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.projet.databinding.ActivityMainBinding;

import java.io.FileInputStream;
import java.io.ObjectInputStream;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setupSpinner();

        binding.btnPlay.setOnClickListener(v -> startGame());
        binding.btnLoad.setOnClickListener(v -> loadLastResult());
        binding.btnRules.setOnClickListener(v -> showRulesDialog());
    }

    private void setupSpinner() {
        List<String> gamesOptions = new ArrayList<>();
        gamesOptions.add("5");
        gamesOptions.add("10");
        gamesOptions.add("15");

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, gamesOptions);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        binding.spinnerGames.setAdapter(adapter);
        binding.spinnerGames.setSelection(0); // "5" est sélectionné par défaut
    }

    private void startGame() {
        int selectedSymbolId = binding.symbolGroup.getCheckedRadioButtonId();
        if (selectedSymbolId == -1) {
            Toast.makeText(this, "Veuillez choisir un symbole (X ou O)", Toast.LENGTH_SHORT).show();
            return;
        }
        RadioButton selectedSymbolButton = findViewById(selectedSymbolId);
        String symbol = selectedSymbolButton.getText().toString();

        int numGames = Integer.parseInt(binding.spinnerGames.getSelectedItem().toString());

        Intent intent = new Intent(MainActivity.this, GameActivity.class);
        intent.putExtra("symbol", symbol);
        intent.putExtra("games", numGames);
        startActivity(intent);
    }

    private void loadLastResult() {
        try {
            FileInputStream fis = openFileInput("last.dat");
            ObjectInputStream ois = new ObjectInputStream(fis);
            TournamentResult result = (TournamentResult) ois.readObject();
            ois.close();

            // CORRECTION : Utilisation des bons noms de méthode (getScoreX, getScoreO)
            String message = "Résultats du dernier tournoi :\n\n" +
                    "Vainqueur final : " + result.getWinner() + "\n\n" +
                    "Victoires de X : " + result.getScoreX() + "\n" +
                    "Victoires de O : " + result.getScoreO() + "\n" +
                    "Parties nulles : " + result.getDraws() + "\n\n" +
                    "Joué en " + result.getTotalGames() + " parties.";

            new AlertDialog.Builder(this)
                    .setTitle("Dernier Résultat Sauvegardé")
                    .setMessage(message)
                    .setPositiveButton("OK", null)
                    .show();

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Aucun résultat de tournoi sauvegardé.", Toast.LENGTH_SHORT).show();
        }
    }

    private void showRulesDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Principe du Jeu X-O")
                .setMessage(
                        "Le but du jeu est d'aligner 3 de vos symboles (X ou O) horizontalement, verticalement ou en diagonale.\n\n" +
                                "Le tournoi se joue en plusieurs manches. Le joueur qui gagne le plus de manches remporte le tournoi !\n\n" +
                                "À la fin du tournoi, le résultat est sauvegardé et peut être consulté via le bouton « Charger Partie »."
                )
                .setPositiveButton("Compris", (dialog, id) -> dialog.dismiss())
                .show();
    }
}

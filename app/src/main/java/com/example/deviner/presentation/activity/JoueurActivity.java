package com.example.deviner.presentation.activity;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.deviner.application.DevinerApplication;
import com.example.deviner.business.JeuService;
import com.example.deviner.model.Joueur;
import com.example.deviner.presentation.action.JoueurAction;

public final class JoueurActivity extends AppCompatActivity implements JoueurAction.Listener {
    private JeuService service;
    private JoueurAction action;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        service = ((DevinerApplication) getApplicationContext()).getJeuService();
        action = new JoueurAction(this);
        action.bind(this);
    }

    @Override
    protected void onStart() {
        super.onStart();
        action.afficherJoueurs(service.getJoueurs(), this);
    }

    @Override
    public void onNomValide(String nom) {
        onJoueurChoisi(service.connecterJoueur(nom));
    }

    @Override
    public void onJoueurChoisi(Joueur joueur) {
        Intent intent = new Intent(this, AccueilActivity.class);
        intent.putExtra(AccueilActivity.EXTRA_JOUEUR, joueur.getId());
        startActivity(intent);
    }
}

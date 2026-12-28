package com.example.deviner.presentation.activity;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.deviner.application.DevinerApplication;
import com.example.deviner.business.JeuService;
import com.example.deviner.model.Joueur;
import com.example.deviner.model.Niveau;
import com.example.deviner.presentation.action.AccueilAction;

public final class AccueilActivity extends AppCompatActivity implements AccueilAction.Listener {
    public static final String EXTRA_JOUEUR = "joueur";

    private JeuService service;
    private AccueilAction action;
    private Joueur joueur;
    private Niveau selection;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        service = ((DevinerApplication) getApplicationContext()).getJeuService();
        action = new AccueilAction(this);
        action.bind(this);
    }

    @Override
    protected void onStart() {
        super.onStart();
        joueur = service.getJoueur(getIntent().getLongExtra(EXTRA_JOUEUR, 0));
        onNiveauSelectionne(service.getNiveau(joueur.getNiveauActuel()));
    }

    @Override
    public void onNiveauSelectionne(Niveau niveau) {
        selection = niveau;
        action.afficher(joueur, service.getNiveaux(), selection, this);
    }

    @Override
    public void onJouer() {
        Intent intent = new Intent(this, PartieActivity.class);
        intent.putExtra(EXTRA_JOUEUR, joueur.getId());
        intent.putExtra(PartieActivity.EXTRA_NIVEAU, selection.getNiveau());
        startActivity(intent);
    }

    @Override
    public void onHistorique() {
        Intent intent = new Intent(this, HistoriqueActivity.class);
        intent.putExtra(EXTRA_JOUEUR, joueur.getId());
        startActivity(intent);
    }

    @Override
    public void onChangerJoueur() {
        finish();
    }
}

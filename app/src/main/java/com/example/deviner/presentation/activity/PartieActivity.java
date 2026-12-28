package com.example.deviner.presentation.activity;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.deviner.application.DevinerApplication;
import com.example.deviner.business.JeuService;
import com.example.deviner.model.Joueur;
import com.example.deviner.model.Niveau;
import com.example.deviner.model.Partie;
import com.example.deviner.model.StatutPartie;
import com.example.deviner.model.Verre;
import com.example.deviner.presentation.action.PartieAction;

public final class PartieActivity extends AppCompatActivity implements PartieAction.Listener {
    public static final String EXTRA_NIVEAU = "niveau";

    private JeuService service;
    private PartieAction action;
    private Joueur joueur;
    private Partie partie;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        service = ((DevinerApplication) getApplicationContext()).getJeuService();
        joueur = service.getJoueur(getIntent().getLongExtra(AccueilActivity.EXTRA_JOUEUR, 0));
        action = new PartieAction(this);
        action.bind(this);
        commencer(service.getNiveau(getIntent().getIntExtra(EXTRA_NIVEAU, 1)));
    }

    private void commencer(Niveau niveau) {
        partie = service.commencerPartie(joueur, niveau);
        action.demarrer(partie, service.getTentativesRestantes(partie));
    }

    @Override
    public void onVerreChoisi(Verre verre) {
        service.jouerTentative(partie, verre);
        action.reveler(partie, verre, service.getTentativesRestantes(partie));
    }

    @Override
    public void onRevelationTerminee() {
        if (partie.getStatus() == StatutPartie.EN_COURS) {
            action.proposerAutreEssai();
        } else {
            action.afficherResultat(partie, service.getNiveauSuivant(partie));
        }
    }

    @Override
    public void onContinuer() {
        Niveau suivant = service.getNiveauSuivant(partie);
        boolean avancer = partie.getStatus() == StatutPartie.GAGNEE && suivant != null;
        commencer(avancer ? suivant : partie.getNiveau());
    }

    @Override
    public void onQuitter() {
        finish();
    }
}

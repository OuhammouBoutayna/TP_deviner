package com.example.deviner.presentation.activity;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.deviner.application.DevinerApplication;
import com.example.deviner.business.JeuService;
import com.example.deviner.model.Joueur;
import com.example.deviner.model.Partie;
import com.example.deviner.presentation.action.HistoriqueAction;

import java.util.List;

public final class HistoriqueActivity extends AppCompatActivity
        implements HistoriqueAction.Listener {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        JeuService service = ((DevinerApplication) getApplicationContext()).getJeuService();
        Joueur joueur = service.getJoueur(
                getIntent().getLongExtra(AccueilActivity.EXTRA_JOUEUR, 0));
        List<Partie> parties = service.getHistorique(joueur);
        new HistoriqueAction(this).bind(parties, service.compterVictoires(parties),
                service.calculerReussite(parties), this);
    }

    @Override
    public void onRetour() {
        finish();
    }
}

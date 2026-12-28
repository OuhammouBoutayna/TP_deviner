package com.example.deviner.presentation.action;

import android.app.Activity;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import com.example.deviner.R;
import com.example.deviner.model.Niveau;
import com.example.deviner.model.Partie;
import com.example.deviner.model.StatutPartie;
import com.example.deviner.model.Verre;
import com.example.deviner.presentation.view.TableView;

public final class PartieAction {
    public interface Listener {
        void onVerreChoisi(Verre verre);

        void onRevelationTerminee();

        void onContinuer();

        void onQuitter();
    }

    private final Activity activity;
    private TableView table;
    private TextView message;
    private TextView essais;
    private View resultat;

    public PartieAction(Activity activity) {
        this.activity = activity;
    }

    public void bind(final Listener listener) {
        activity.setContentView(R.layout.activity_partie);
        Marges.appliquer(activity, activity.findViewById(R.id.racine));
        table = activity.findViewById(R.id.table);
        message = activity.findViewById(R.id.message);
        essais = activity.findViewById(R.id.essais);
        resultat = activity.findViewById(R.id.resultat);
        table.setListener(new TableView.Listener() {
            @Override
            public void onMelangeCommence() {
                message.setText(R.string.suivez_le_verre);
            }

            @Override
            public void onChoixPossible() {
                message.setText(R.string.ou_est_la_piece);
            }

            @Override
            public void onVerreChoisi(Verre verre) {
                listener.onVerreChoisi(verre);
            }

            @Override
            public void onRevelationTerminee() {
                listener.onRevelationTerminee();
            }
        });
        activity.findViewById(R.id.boutonRetour).setOnClickListener(v -> listener.onQuitter());
        activity.findViewById(R.id.boutonAccueil).setOnClickListener(v -> listener.onQuitter());
        activity.findViewById(R.id.boutonContinuer).setOnClickListener(v -> listener.onContinuer());
    }

    public void demarrer(Partie partie, int restantes) {
        ((TextView) activity.findViewById(R.id.titreNiveau)).setText(
                activity.getString(R.string.niveau_numero, partie.getNiveau().getNiveau()));
        afficherEssais(restantes);
        resultat.setVisibility(View.INVISIBLE);
        message.setVisibility(View.VISIBLE);
        message.setText(R.string.regardez_la_piece);
        table.demarrer(partie);
    }

    public void reveler(Partie partie, Verre verre, int restantes) {
        message.setText("");
        afficherEssais(restantes);
        table.reveler(verre, partie.getStatus() == StatutPartie.GAGNEE,
                partie.getStatus() == StatutPartie.PERDUE);
    }

    public void proposerAutreEssai() {
        message.setText(R.string.encore_un_essai);
    }

    public void afficherResultat(Partie partie, Niveau suivant) {
        boolean gagnee = partie.getStatus() == StatutPartie.GAGNEE;
        TextView titre = activity.findViewById(R.id.titreResultat);
        TextView detail = activity.findViewById(R.id.detailResultat);
        Button continuer = activity.findViewById(R.id.boutonContinuer);
        int numero = partie.getNiveau().getNiveau();
        if (!gagnee) {
            titre.setText(R.string.perdu);
            detail.setText(activity.getString(R.string.perdu_detail, numero));
            continuer.setText(R.string.reessayer);
        } else if (suivant != null) {
            titre.setText(activity.getString(R.string.niveau_gagne, numero));
            detail.setText(activity.getString(R.string.gagne_detail, suivant.getNiveau()));
            continuer.setText(R.string.niveau_suivant);
        } else {
            titre.setText(R.string.dernier_gagne);
            detail.setText(R.string.dernier_gagne_detail);
            continuer.setText(R.string.rejouer);
        }
        message.setVisibility(View.INVISIBLE);
        resultat.setVisibility(View.VISIBLE);
    }

    private void afficherEssais(int restantes) {
        essais.setText(activity.getResources()
                .getQuantityString(R.plurals.essais, restantes, restantes));
    }
}

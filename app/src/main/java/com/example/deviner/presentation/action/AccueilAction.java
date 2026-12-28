package com.example.deviner.presentation.action;

import android.app.Activity;
import android.content.res.Resources;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.TextView;

import com.example.deviner.R;
import com.example.deviner.model.Joueur;
import com.example.deviner.model.Niveau;
import com.example.deviner.presentation.view.TableView;

import java.util.List;

public final class AccueilAction {
    public interface Listener {
        void onNiveauSelectionne(Niveau niveau);

        void onJouer();

        void onHistorique();

        void onChangerJoueur();
    }

    private final Activity activity;

    public AccueilAction(Activity activity) {
        this.activity = activity;
    }

    public void bind(final Listener listener) {
        activity.setContentView(R.layout.activity_accueil);
        Marges.appliquer(activity, activity.findViewById(R.id.racine));
        activity.findViewById(R.id.boutonJouer).setOnClickListener(v -> listener.onJouer());
        activity.findViewById(R.id.boutonHistorique)
                .setOnClickListener(v -> listener.onHistorique());
        activity.findViewById(R.id.boutonJoueur)
                .setOnClickListener(v -> listener.onChangerJoueur());
    }

    public void afficher(Joueur joueur, List<Niveau> niveaux, Niveau selection,
                         final Listener listener) {
        Resources res = activity.getResources();
        ((TextView) activity.findViewById(R.id.nomJoueur)).setText(joueur.getNom());
        ((TextView) activity.findViewById(R.id.titreNiveau))
                .setText(res.getString(R.string.niveau_numero, selection.getNiveau()));
        ((TextView) activity.findViewById(R.id.regleNiveau)).setText(res.getString(
                R.string.regle_niveau,
                res.getQuantityString(R.plurals.verres, selection.getNbrVerre(),
                        selection.getNbrVerre()),
                res.getQuantityString(R.plurals.echanges, selection.getNbrRotation(),
                        selection.getNbrRotation()),
                res.getQuantityString(R.plurals.essais, selection.getNbrTentative(),
                        selection.getNbrTentative())));
        ((TableView) activity.findViewById(R.id.table)).afficherApercu(selection.getNbrVerre());

        ViewGroup grille = activity.findViewById(R.id.grilleNiveaux);
        grille.removeAllViews();
        for (final Niveau niveau : niveaux) {
            TextView jeton = (TextView) LayoutInflater.from(activity)
                    .inflate(R.layout.item_niveau, grille, false);
            int numero = niveau.getNiveau();
            boolean debloque = numero <= joueur.getNiveauActuel();
            jeton.setText(String.valueOf(numero));
            jeton.setEnabled(debloque);
            jeton.setSelected(numero == selection.getNiveau());
            jeton.setContentDescription(res.getString(
                    debloque ? R.string.niveau_numero : R.string.niveau_verrouille, numero));
            if (debloque) {
                jeton.setOnClickListener(v -> listener.onNiveauSelectionne(niveau));
            }
            grille.addView(jeton);
        }
    }
}

package com.example.deviner.presentation.action;

import android.app.Activity;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.TextView;

import com.example.deviner.R;
import com.example.deviner.model.Joueur;

import java.util.List;

public final class JoueurAction {
    public interface Listener {
        void onNomValide(String nom);

        void onJoueurChoisi(Joueur joueur);
    }

    private final Activity activity;
    private EditText champNom;

    public JoueurAction(Activity activity) {
        this.activity = activity;
    }

    public void bind(final Listener listener) {
        activity.setContentView(R.layout.activity_joueur);
        Marges.appliquer(activity, activity.findViewById(R.id.racine));
        champNom = activity.findViewById(R.id.champNom);
        champNom.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView vue, int action, KeyEvent event) {
                if (action != EditorInfo.IME_ACTION_DONE) return false;
                valider(listener);
                return true;
            }
        });
        activity.findViewById(R.id.boutonCommencer).setOnClickListener(v -> valider(listener));
    }

    private void valider(Listener listener) {
        String nom = champNom.getText().toString().trim();
        if (nom.isEmpty()) {
            champNom.setError(activity.getString(R.string.nom_obligatoire));
            champNom.requestFocus();
        } else {
            listener.onNomValide(nom);
        }
    }

    public void afficherJoueurs(List<Joueur> joueurs, final Listener listener) {
        champNom.setText("");
        activity.findViewById(R.id.titreJoueurs)
                .setVisibility(joueurs.isEmpty() ? View.GONE : View.VISIBLE);
        ViewGroup liste = activity.findViewById(R.id.listeJoueurs);
        liste.removeAllViews();
        for (final Joueur joueur : joueurs) {
            View ligne = LayoutInflater.from(activity).inflate(R.layout.item_joueur, liste, false);
            ((TextView) ligne.findViewById(R.id.nomJoueur)).setText(joueur.getNom());
            ((TextView) ligne.findViewById(R.id.niveauJoueur)).setText(
                    activity.getString(R.string.niveau_numero, joueur.getNiveauActuel()));
            ligne.setOnClickListener(v -> listener.onJoueurChoisi(joueur));
            liste.addView(ligne);
        }
    }
}

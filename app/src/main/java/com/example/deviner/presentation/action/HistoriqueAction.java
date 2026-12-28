package com.example.deviner.presentation.action;

import android.app.Activity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import com.example.deviner.R;
import com.example.deviner.model.Partie;
import com.example.deviner.model.StatutPartie;

import java.text.DateFormat;
import java.util.List;

public final class HistoriqueAction {
    public interface Listener {
        void onRetour();
    }

    private final Activity activity;

    public HistoriqueAction(Activity activity) {
        this.activity = activity;
    }

    public void bind(List<Partie> parties, int victoires, int reussite, final Listener listener) {
        activity.setContentView(R.layout.activity_historique);
        Marges.appliquer(activity, activity.findViewById(R.id.racine));
        activity.findViewById(R.id.boutonRetour).setOnClickListener(v -> listener.onRetour());
        ((TextView) activity.findViewById(R.id.totalParties))
                .setText(String.valueOf(parties.size()));
        ((TextView) activity.findViewById(R.id.totalVictoires)).setText(String.valueOf(victoires));
        ((TextView) activity.findViewById(R.id.tauxReussite))
                .setText(activity.getString(R.string.pourcentage, reussite));

        // L'historique grandit sans limite : ListView recycle les lignes.
        ListView liste = activity.findViewById(R.id.listeParties);
        liste.setEmptyView(activity.findViewById(R.id.historiqueVide));
        liste.setAdapter(new PartiesAdapter(activity, parties));
    }

    private static final class PartiesAdapter extends ArrayAdapter<Partie> {
        private final DateFormat format =
                DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT);

        PartiesAdapter(Activity activity, List<Partie> parties) {
            super(activity, R.layout.item_partie, parties);
        }

        @Override
        public boolean isEnabled(int position) {
            return false;
        }

        @Override
        public View getView(int position, View recyclee, ViewGroup parent) {
            View ligne = recyclee != null ? recyclee : LayoutInflater.from(getContext())
                    .inflate(R.layout.item_partie, parent, false);
            Partie partie = getItem(position);
            int essais = partie.getTentatives().size();
            ((TextView) ligne.findViewById(R.id.niveauPartie)).setText(getContext()
                    .getString(R.string.niveau_numero, partie.getNiveau().getNiveau()));
            ((TextView) ligne.findViewById(R.id.datePartie))
                    .setText(format.format(partie.getDateDebut()));
            ((TextView) ligne.findViewById(R.id.essaisPartie)).setText(getContext().getResources()
                    .getQuantityString(R.plurals.essais, essais, essais));

            TextView statut = ligne.findViewById(R.id.statutPartie);
            StatutPartie valeur = partie.getStatus();
            statut.setText(valeur == StatutPartie.GAGNEE ? R.string.statut_gagnee
                    : valeur == StatutPartie.PERDUE ? R.string.statut_perdue
                    : R.string.statut_en_cours);
            statut.setTextColor(getContext().getColor(valeur == StatutPartie.GAGNEE
                    ? R.color.laiton : valeur == StatutPartie.PERDUE
                    ? R.color.corail : R.color.ivoire_doux));
            return ligne;
        }
    }
}

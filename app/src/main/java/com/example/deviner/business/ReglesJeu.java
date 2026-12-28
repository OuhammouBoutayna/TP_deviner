package com.example.deviner.business;

import com.example.deviner.model.Niveau;
import com.example.deviner.model.Partie;
import com.example.deviner.model.Rotation;
import com.example.deviner.model.Verre;

import java.util.List;

/** Règles de gestion du jeu : limites, valeurs de départ et contraintes entre les objets. */
final class ReglesJeu {
    static final int NIVEAU_DE_DEPART = 1;
    static final int MIN_VERRES = 2;
    static final int MAX_VERRES = 5;

    private ReglesJeu() {
    }

    static void verifierNiveau(Niveau niveau) {
        exiger(niveau.getNbrVerre() >= MIN_VERRES && niveau.getNbrVerre() <= MAX_VERRES,
                "Un niveau utilise 2 à 5 verres");
        exiger(niveau.getNbrTentative() >= 1
                        && niveau.getNbrTentative() < niveau.getNbrVerre(),
                "Il faut au moins un essai, et moins d'essais que de verres");
    }

    static void verifierPartie(Partie partie) {
        exiger(partie.getVerres().size() == partie.getNiveau().getNbrVerre(),
                "La partie doit avoir le nombre de verres du niveau");
        exiger(partie.getVerres().contains(partie.getVerrePiece()),
                "Le verre de la pièce doit être dans la partie");
        for (Rotation rotation : partie.getRotations()) {
            verifierRotation(rotation, partie);
        }
    }

    private static void verifierRotation(Rotation rotation, Partie partie) {
        List<Verre> verres = rotation.getVerres();
        exiger(verres.size() == 2 && verres.get(0) != verres.get(1),
                "Une rotation échange deux verres distincts");
        exiger(partie.getVerres().containsAll(verres),
                "Les deux verres doivent être dans la même partie");
    }

    private static void exiger(boolean condition, String message) {
        if (!condition) throw new IllegalArgumentException(message);
    }
}

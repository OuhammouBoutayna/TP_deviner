package com.example.deviner.business;

import com.example.deviner.model.Joueur;
import com.example.deviner.model.Niveau;
import com.example.deviner.model.Partie;
import com.example.deviner.model.Tentative;
import com.example.deviner.model.Verre;

import java.util.List;

/** Cas d'utilisation du jeu de la pièce cachée. */
public interface JeuService {
    List<Joueur> getJoueurs();

    Joueur getJoueur(long id);

    /** Retrouve le joueur qui porte ce nom, ou le crée au niveau 1. */
    Joueur connecterJoueur(String nom);

    List<Niveau> getNiveaux();

    Niveau getNiveau(int numero);

    boolean estDebloque(Joueur joueur, Niveau niveau);

    /** Niveau qui suit celui de la partie, ou null après le dernier. */
    Niveau getNiveauSuivant(Partie partie);

    /** Cache la pièce, prépare le mélange et enregistre la partie. */
    Partie commencerPartie(Joueur joueur, Niveau niveau);

    /** Enregistre le choix, met à jour le statut et débloque le niveau suivant si besoin. */
    Tentative jouerTentative(Partie partie, Verre verre);

    int getTentativesRestantes(Partie partie);

    List<Partie> getHistorique(Joueur joueur);

    int compterVictoires(List<Partie> parties);

    /** Pourcentage de victoires parmi les parties terminées. */
    int calculerReussite(List<Partie> parties);
}

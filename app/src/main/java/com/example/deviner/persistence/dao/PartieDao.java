package com.example.deviner.persistence.dao;

import com.example.deviner.model.Joueur;
import com.example.deviner.model.Partie;
import com.example.deviner.model.Tentative;

import java.util.List;

/** Agrégat Partie : la partie avec ses verres, ses rotations et ses tentatives. */
public interface PartieDao {
    long insert(Partie partie);

    /** Parties du joueur, de la plus récente à la plus ancienne. */
    List<Partie> getByJoueur(Joueur joueur);

    /** Enregistre la tentative et le nouveau statut de sa partie en une seule opération. */
    long insertTentative(Tentative tentative);
}

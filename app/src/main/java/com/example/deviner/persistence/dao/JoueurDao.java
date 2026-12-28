package com.example.deviner.persistence.dao;

import com.example.deviner.model.Joueur;

import java.util.List;

public interface JoueurDao {
    long insert(Joueur joueur);

    Joueur getById(long id);

    Joueur getByNom(String nom);

    List<Joueur> getAll();

    boolean update(Joueur joueur);
}

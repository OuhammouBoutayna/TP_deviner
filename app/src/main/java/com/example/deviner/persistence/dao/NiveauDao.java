package com.example.deviner.persistence.dao;

import com.example.deviner.model.Niveau;

import java.util.List;

public interface NiveauDao {
    Niveau getByNumero(int numero);

    /** Niveaux triés du plus facile au plus difficile. */
    List<Niveau> getAll();
}

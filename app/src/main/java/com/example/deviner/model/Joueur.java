package com.example.deviner.model;

import java.util.ArrayList;
import java.util.List;

public class Joueur {
    private long id;
    private String nom;
    private int niveauActuel;
    private List<Partie> parties = new ArrayList<>();

    public Joueur() {
    }

    public Joueur(long id, String nom, int niveauActuel) {
        this.id = id;
        this.nom = nom;
        this.niveauActuel = niveauActuel;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public int getNiveauActuel() {
        return niveauActuel;
    }

    public void setNiveauActuel(int niveauActuel) {
        this.niveauActuel = niveauActuel;
    }

    public List<Partie> getParties() {
        return parties;
    }

    public void setParties(List<Partie> parties) {
        this.parties = parties;
    }
}

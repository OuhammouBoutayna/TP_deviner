package com.example.deviner.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class Partie {
    private long id;
    private StatutPartie status;
    private Date dateDebut;
    private Joueur joueur;
    private Niveau niveau;
    private List<Verre> verres = new ArrayList<>();
    private Verre verrePiece;

    public Partie() {
    }

    public Partie(Joueur joueur, Niveau niveau, Date dateDebut, StatutPartie status) {
        this.status = status;
        this.joueur = joueur;
        this.niveau = niveau;
        this.dateDebut = dateDebut;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public StatutPartie getStatus() {
        return status;
    }

    public void setStatus(StatutPartie status) {
        this.status = status;
    }

    public Date getDateDebut() {
        return dateDebut;
    }

    public void setDateDebut(Date dateDebut) {
        this.dateDebut = dateDebut;
    }

    public Joueur getJoueur() {
        return joueur;
    }

    public void setJoueur(Joueur joueur) {
        this.joueur = joueur;
    }

    public Niveau getNiveau() {
        return niveau;
    }

    public void setNiveau(Niveau niveau) {
        this.niveau = niveau;
    }

    /** Verres dans leur ordre de départ. */
    public List<Verre> getVerres() {
        return Collections.unmodifiableList(verres);
    }

    public void setVerres(List<Verre> verres) {
        this.verres = new ArrayList<>(verres);
        for (Verre verre : verres) {
            verre.setPartie(this);
        }
    }

    public Verre getVerrePiece() {
        return verrePiece;
    }

    public void setVerrePiece(Verre verrePiece) {
        this.verrePiece = verrePiece;
    }

    /** Tentatives retrouvées par les verres, triées par numéro. */
    public List<Tentative> getTentatives() {
        List<Tentative> tentatives = new ArrayList<>();
        for (Verre verre : verres) {
            tentatives.addAll(verre.getTentatives());
        }
        tentatives.sort(Comparator.comparingInt(tentative -> tentative.getNumero()));
        return tentatives;
    }

    /** Rotations retrouvées par les verres, triées par ordre. */
    public List<Rotation> getRotations() {
        Set<Rotation> uniques = new LinkedHashSet<>();
        for (Verre verre : verres) {
            uniques.addAll(verre.getRotations());
        }
        List<Rotation> rotations = new ArrayList<>(uniques);
        rotations.sort(Comparator.comparingInt(rotation -> rotation.getOrder()));
        return rotations;
    }
}

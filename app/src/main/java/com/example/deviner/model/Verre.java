package com.example.deviner.model;

import java.util.ArrayList;
import java.util.List;

/** Verre d'une partie. {@code num} est fixe et donne la position de départ. */
public class Verre {
    private int num;
    private Partie partie;
    private List<Tentative> tentatives = new ArrayList<>();
    private List<Rotation> rotations = new ArrayList<>();

    public Verre() {
    }

    public Verre(int num) {
        this.num = num;
    }

    public int getNum() {
        return num;
    }

    public void setNum(int num) {
        this.num = num;
    }

    public Partie getPartie() {
        return partie;
    }

    public void setPartie(Partie partie) {
        this.partie = partie;
    }

    public List<Tentative> getTentatives() {
        return tentatives;
    }

    public void setTentatives(List<Tentative> tentatives) {
        this.tentatives = tentatives;
    }

    public List<Rotation> getRotations() {
        return rotations;
    }

    public void setRotations(List<Rotation> rotations) {
        this.rotations = rotations;
    }
}

package com.example.deviner.model;

/** Règles de difficulté. {@code speed} est exprimée en rotations par minute. */
public class Niveau {
    private int niveau;
    private int nbrVerre;
    private int speed;
    private int nbrRotation;
    private int nbrTentative;

    public Niveau() {
    }

    public Niveau(int niveau, int nbrVerre, int speed, int nbrRotation, int nbrTentative) {
        this.niveau = niveau;
        this.nbrVerre = nbrVerre;
        this.speed = speed;
        this.nbrRotation = nbrRotation;
        this.nbrTentative = nbrTentative;
    }

    public int getNiveau() {
        return niveau;
    }

    public void setNiveau(int niveau) {
        this.niveau = niveau;
    }

    public int getNbrVerre() {
        return nbrVerre;
    }

    public void setNbrVerre(int nbrVerre) {
        this.nbrVerre = nbrVerre;
    }

    public int getSpeed() {
        return speed;
    }

    public void setSpeed(int speed) {
        this.speed = speed;
    }

    public int getNbrRotation() {
        return nbrRotation;
    }

    public void setNbrRotation(int nbrRotation) {
        this.nbrRotation = nbrRotation;
    }

    public int getNbrTentative() {
        return nbrTentative;
    }

    public void setNbrTentative(int nbrTentative) {
        this.nbrTentative = nbrTentative;
    }
}

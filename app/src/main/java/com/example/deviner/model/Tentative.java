package com.example.deviner.model;

import java.util.Date;

/** Choix d'un verre par le joueur. Sa partie est celle du verre choisi. */
public class Tentative {
    private long id;
    private int numero;
    private Date date;
    private Verre verre;

    public Tentative() {
    }

    /** Crée la tentative et l'attache au verre choisi. */
    public Tentative(long id, int numero, Date date, Verre verre) {
        this.id = id;
        this.numero = numero;
        this.date = date;
        this.verre = verre;
        verre.getTentatives().add(this);
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public int getNumero() {
        return numero;
    }

    public void setNumero(int numero) {
        this.numero = numero;
    }

    public Date getDate() {
        return date;
    }

    public void setDate(Date date) {
        this.date = date;
    }

    public Verre getVerre() {
        return verre;
    }

    public void setVerre(Verre verre) {
        this.verre = verre;
    }
}

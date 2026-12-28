package com.example.deviner.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Échange de position entre deux verres. */
public class Rotation {
    private int order;
    private List<Verre> verres = new ArrayList<>();

    public Rotation() {
    }

    /** Crée la rotation et l'attache à ses deux verres. */
    public Rotation(int order, Verre premier, Verre second) {
        this.order = order;
        List<Verre> paire = new ArrayList<>();
        paire.add(premier);
        paire.add(second);
        setVerres(paire);
        premier.getRotations().add(this);
        second.getRotations().add(this);
    }

    public int getOrder() {
        return order;
    }

    public void setOrder(int order) {
        this.order = order;
    }

    public List<Verre> getVerres() {
        return Collections.unmodifiableList(verres);
    }

    public void setVerres(List<Verre> verres) {
        this.verres = new ArrayList<>(verres);
    }
}

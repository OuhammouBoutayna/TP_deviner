package com.example.deviner.application;

import android.content.Context;

import com.example.deviner.persistence.dao.JoueurDao;
import com.example.deviner.persistence.dao.NiveauDao;
import com.example.deviner.persistence.dao.PartieDao;
import com.example.deviner.persistence.database.SQLiteDatabaseHelper;
import com.example.deviner.persistence.sqlite.SQLiteJoueurDao;
import com.example.deviner.persistence.sqlite.SQLiteNiveauDao;
import com.example.deviner.persistence.sqlite.SQLitePartieDao;

/** Construit la base et choisit l'implémentation des DAO. */
public final class AppContainer {
    private final JoueurDao joueurDao;
    private final NiveauDao niveauDao;
    private final PartieDao partieDao;

    public AppContainer(Context context) {
        SQLiteDatabaseHelper helper = new SQLiteDatabaseHelper(context.getApplicationContext());
        joueurDao = new SQLiteJoueurDao(helper);
        niveauDao = new SQLiteNiveauDao(helper);
        partieDao = new SQLitePartieDao(helper);
    }

    public JoueurDao getJoueurDao() {
        return joueurDao;
    }

    public NiveauDao getNiveauDao() {
        return niveauDao;
    }

    public PartieDao getPartieDao() {
        return partieDao;
    }
}

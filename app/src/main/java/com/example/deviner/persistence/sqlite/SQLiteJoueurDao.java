package com.example.deviner.persistence.sqlite;

import android.content.ContentValues;
import android.database.Cursor;

import com.example.deviner.model.Joueur;
import com.example.deviner.persistence.dao.JoueurDao;
import com.example.deviner.persistence.database.SQLiteDatabaseHelper;

import java.util.ArrayList;
import java.util.List;

public final class SQLiteJoueurDao implements JoueurDao {
    private static final String SELECT = "SELECT id, nom, niveau_actuel FROM joueur ";

    private final SQLiteDatabaseHelper helper;

    public SQLiteJoueurDao(SQLiteDatabaseHelper helper) {
        this.helper = helper;
    }

    @Override
    public long insert(Joueur joueur) {
        long id = helper.getWritableDatabase().insertOrThrow("joueur", null, valeurs(joueur));
        joueur.setId(id);
        return id;
    }

    @Override
    public Joueur getById(long id) {
        return premier(lire(SELECT + "WHERE id = ?", String.valueOf(id)));
    }

    @Override
    public Joueur getByNom(String nom) {
        return premier(lire(SELECT + "WHERE nom = ?", nom));
    }

    @Override
    public List<Joueur> getAll() {
        return lire(SELECT + "ORDER BY nom");
    }

    @Override
    public boolean update(Joueur joueur) {
        return helper.getWritableDatabase().update("joueur", valeurs(joueur), "id = ?",
                new String[]{String.valueOf(joueur.getId())}) > 0;
    }

    private ContentValues valeurs(Joueur joueur) {
        ContentValues valeurs = new ContentValues();
        valeurs.put("nom", joueur.getNom());
        valeurs.put("niveau_actuel", joueur.getNiveauActuel());
        return valeurs;
    }

    private Joueur premier(List<Joueur> joueurs) {
        return joueurs.isEmpty() ? null : joueurs.get(0);
    }

    private List<Joueur> lire(String sql, String... arguments) {
        List<Joueur> joueurs = new ArrayList<>();
        try (Cursor c = helper.getReadableDatabase().rawQuery(sql, arguments)) {
            while (c.moveToNext()) {
                joueurs.add(new Joueur(c.getLong(0), c.getString(1), c.getInt(2)));
            }
        }
        return joueurs;
    }
}

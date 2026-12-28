package com.example.deviner.persistence.sqlite;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.deviner.model.Joueur;
import com.example.deviner.model.Niveau;
import com.example.deviner.model.Partie;
import com.example.deviner.model.Rotation;
import com.example.deviner.model.StatutPartie;
import com.example.deviner.model.Tentative;
import com.example.deviner.model.Verre;
import com.example.deviner.persistence.dao.PartieDao;
import com.example.deviner.persistence.database.SQLiteDatabaseHelper;

import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class SQLitePartieDao implements PartieDao {
    private final SQLiteDatabaseHelper helper;

    public SQLitePartieDao(SQLiteDatabaseHelper helper) {
        this.helper = helper;
    }

    @Override
    public long insert(Partie partie) {
        SQLiteDatabase db = helper.getWritableDatabase();
        db.beginTransaction();
        try {
            ContentValues valeurs = new ContentValues();
            valeurs.put("status", partie.getStatus().name());
            valeurs.put("date_debut", partie.getDateDebut().getTime());
            valeurs.put("joueur_id", partie.getJoueur().getId());
            valeurs.put("niveau", partie.getNiveau().getNiveau());
            valeurs.put("verre_piece_num", partie.getVerrePiece().getNum());
            long id = db.insertOrThrow("partie", null, valeurs);

            for (Verre verre : partie.getVerres()) {
                ContentValues v = new ContentValues();
                v.put("partie_id", id);
                v.put("num", verre.getNum());
                db.insertOrThrow("verre", null, v);
            }
            for (Rotation rotation : partie.getRotations()) {
                ContentValues r = new ContentValues();
                r.put("partie_id", id);
                r.put("ordre", rotation.getOrder());
                r.put("verre1_num", rotation.getVerres().get(0).getNum());
                r.put("verre2_num", rotation.getVerres().get(1).getNum());
                db.insertOrThrow("rotation", null, r);
            }
            db.setTransactionSuccessful();
            partie.setId(id);
            return id;
        } finally {
            db.endTransaction();
        }
    }

    @Override
    public long insertTentative(Tentative tentative) {
        Partie partie = tentative.getVerre().getPartie();
        SQLiteDatabase db = helper.getWritableDatabase();
        db.beginTransaction();
        try {
            ContentValues valeurs = new ContentValues();
            valeurs.put("numero", tentative.getNumero());
            valeurs.put("date", tentative.getDate().getTime());
            valeurs.put("partie_id", partie.getId());
            valeurs.put("verre_num", tentative.getVerre().getNum());
            long id = db.insertOrThrow("tentative", null, valeurs);

            ContentValues statut = new ContentValues();
            statut.put("status", partie.getStatus().name());
            db.update("partie", statut, "id = ?",
                    new String[]{String.valueOf(partie.getId())});
            db.setTransactionSuccessful();
            tentative.setId(id);
            return id;
        } finally {
            db.endTransaction();
        }
    }

    @Override
    public List<Partie> getByJoueur(Joueur joueur) {
        String[] argument = {String.valueOf(joueur.getId())};
        SQLiteDatabase db = helper.getReadableDatabase();
        Map<Long, Partie> parties = new LinkedHashMap<>();
        Map<Long, Integer> pieces = new LinkedHashMap<>();
        Map<Long, List<Verre>> verres = new LinkedHashMap<>();

        try (Cursor c = db.rawQuery("SELECT p.id, p.status, p.date_debut, p.verre_piece_num,"
                + " n.niveau, n.nbr_verre, n.speed, n.nbr_rotation, n.nbr_tentative"
                + " FROM partie p JOIN niveau n ON n.niveau = p.niveau"
                + " WHERE p.joueur_id = ? ORDER BY p.date_debut DESC, p.id DESC", argument)) {
            while (c.moveToNext()) {
                Niveau niveau = new Niveau(c.getInt(4), c.getInt(5), c.getInt(6),
                        c.getInt(7), c.getInt(8));
                Partie partie = new Partie(joueur, niveau, new Date(c.getLong(2)),
                        StatutPartie.valueOf(c.getString(1)));
                partie.setId(c.getLong(0));
                parties.put(partie.getId(), partie);
                pieces.put(partie.getId(), c.getInt(3));
                verres.put(partie.getId(), new ArrayList<>());
            }
        }
        try (Cursor c = db.rawQuery("SELECT v.partie_id, v.num FROM verre v"
                + " JOIN partie p ON p.id = v.partie_id"
                + " WHERE p.joueur_id = ? ORDER BY v.partie_id, v.num", argument)) {
            while (c.moveToNext()) {
                verres.get(c.getLong(0)).add(new Verre(c.getInt(1)));
            }
        }
        for (Partie partie : parties.values()) {
            partie.setVerres(verres.get(partie.getId()));
            partie.setVerrePiece(verre(partie, pieces.get(partie.getId())));
        }
        try (Cursor c = db.rawQuery("SELECT r.partie_id, r.ordre, r.verre1_num, r.verre2_num"
                + " FROM rotation r JOIN partie p ON p.id = r.partie_id"
                + " WHERE p.joueur_id = ?", argument)) {
            while (c.moveToNext()) {
                Partie partie = parties.get(c.getLong(0));
                new Rotation(c.getInt(1), verre(partie, c.getInt(2)), verre(partie, c.getInt(3)));
            }
        }
        try (Cursor c = db.rawQuery("SELECT t.partie_id, t.id, t.numero, t.date, t.verre_num"
                + " FROM tentative t JOIN partie p ON p.id = t.partie_id"
                + " WHERE p.joueur_id = ?", argument)) {
            while (c.moveToNext()) {
                new Tentative(c.getLong(1), c.getInt(2), new Date(c.getLong(3)),
                        verre(parties.get(c.getLong(0)), c.getInt(4)));
            }
        }
        return new ArrayList<>(parties.values());
    }

    private Verre verre(Partie partie, int num) {
        for (Verre verre : partie.getVerres()) {
            if (verre.getNum() == num) return verre;
        }
        throw new IllegalStateException("Verre " + num + " absent de la partie " + partie.getId());
    }
}

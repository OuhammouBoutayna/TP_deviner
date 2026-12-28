package com.example.deviner.persistence.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public final class SQLiteDatabaseHelper extends SQLiteOpenHelper {
    private static final String NOM = "deviner.db";
    private static final int VERSION = 1;

    /** niveau, nbr_verre, speed (rotations par minute), nbr_rotation, nbr_tentative. */
    private static final int[][] NIVEAUX = {
            {1, 2, 75, 4, 1},
            {2, 3, 75, 5, 1},
            {3, 3, 100, 7, 1},
            {4, 3, 130, 9, 1},
            {5, 4, 100, 8, 2},
            {6, 4, 130, 10, 2},
            {7, 4, 160, 12, 1},
            {8, 5, 130, 12, 2},
            {9, 5, 165, 15, 2},
            {10, 5, 200, 18, 1},
    };

    public SQLiteDatabaseHelper(Context context) {
        super(context, NOM, null, VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE joueur ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "nom TEXT NOT NULL COLLATE NOCASE UNIQUE,"
                + "niveau_actuel INTEGER NOT NULL REFERENCES niveau(niveau))");
        db.execSQL("CREATE TABLE niveau ("
                + "niveau INTEGER PRIMARY KEY,"
                + "nbr_verre INTEGER NOT NULL CHECK (nbr_verre BETWEEN 2 AND 5),"
                + "speed INTEGER NOT NULL CHECK (speed > 0),"
                + "nbr_rotation INTEGER NOT NULL CHECK (nbr_rotation > 0),"
                + "nbr_tentative INTEGER NOT NULL CHECK (nbr_tentative BETWEEN 1 AND nbr_verre - 1))");
        // La clé (partie, num) garantit que la pièce, les rotations et les
        // tentatives désignent toujours un verre de la bonne partie.
        db.execSQL("CREATE TABLE partie ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "status TEXT NOT NULL,"
                + "date_debut INTEGER NOT NULL,"
                + "joueur_id INTEGER NOT NULL REFERENCES joueur(id),"
                + "niveau INTEGER NOT NULL REFERENCES niveau(niveau),"
                + "verre_piece_num INTEGER NOT NULL,"
                + "FOREIGN KEY (id, verre_piece_num) REFERENCES verre(partie_id, num)"
                + " DEFERRABLE INITIALLY DEFERRED)");
        db.execSQL("CREATE TABLE verre ("
                + "partie_id INTEGER NOT NULL REFERENCES partie(id) ON DELETE CASCADE,"
                + "num INTEGER NOT NULL CHECK (num BETWEEN 1 AND 5),"
                + "PRIMARY KEY (partie_id, num))");
        db.execSQL("CREATE TABLE rotation ("
                + "partie_id INTEGER NOT NULL,"
                + "ordre INTEGER NOT NULL,"
                + "verre1_num INTEGER NOT NULL,"
                + "verre2_num INTEGER NOT NULL CHECK (verre2_num <> verre1_num),"
                + "PRIMARY KEY (partie_id, ordre),"
                + "FOREIGN KEY (partie_id, verre1_num) REFERENCES verre(partie_id, num) ON DELETE CASCADE,"
                + "FOREIGN KEY (partie_id, verre2_num) REFERENCES verre(partie_id, num) ON DELETE CASCADE)");
        db.execSQL("CREATE TABLE tentative ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "numero INTEGER NOT NULL,"
                + "date INTEGER NOT NULL,"
                + "partie_id INTEGER NOT NULL,"
                + "verre_num INTEGER NOT NULL,"
                + "UNIQUE (partie_id, numero),"
                + "FOREIGN KEY (partie_id, verre_num) REFERENCES verre(partie_id, num) ON DELETE CASCADE)");
        db.execSQL("CREATE INDEX idx_partie_joueur ON partie(joueur_id, date_debut)");

        for (int[] n : NIVEAUX) {
            db.execSQL("INSERT INTO niveau VALUES (?, ?, ?, ?, ?)",
                    new Object[]{n[0], n[1], n[2], n[3], n[4]});
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int ancienne, int nouvelle) {
        // Première version du schéma : aucune migration.
    }
}

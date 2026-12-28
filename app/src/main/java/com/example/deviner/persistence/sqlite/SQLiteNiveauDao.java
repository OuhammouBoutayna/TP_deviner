package com.example.deviner.persistence.sqlite;

import android.database.Cursor;

import com.example.deviner.model.Niveau;
import com.example.deviner.persistence.dao.NiveauDao;
import com.example.deviner.persistence.database.SQLiteDatabaseHelper;

import java.util.ArrayList;
import java.util.List;

public final class SQLiteNiveauDao implements NiveauDao {
    private static final String SELECT =
            "SELECT niveau, nbr_verre, speed, nbr_rotation, nbr_tentative FROM niveau ";

    private final SQLiteDatabaseHelper helper;

    public SQLiteNiveauDao(SQLiteDatabaseHelper helper) {
        this.helper = helper;
    }

    @Override
    public Niveau getByNumero(int numero) {
        List<Niveau> niveaux = lire(SELECT + "WHERE niveau = ?", String.valueOf(numero));
        return niveaux.isEmpty() ? null : niveaux.get(0);
    }

    @Override
    public List<Niveau> getAll() {
        return lire(SELECT + "ORDER BY niveau");
    }

    private List<Niveau> lire(String sql, String... arguments) {
        List<Niveau> niveaux = new ArrayList<>();
        try (Cursor c = helper.getReadableDatabase().rawQuery(sql, arguments)) {
            while (c.moveToNext()) {
                niveaux.add(new Niveau(c.getInt(0), c.getInt(1), c.getInt(2),
                        c.getInt(3), c.getInt(4)));
            }
        }
        return niveaux;
    }
}

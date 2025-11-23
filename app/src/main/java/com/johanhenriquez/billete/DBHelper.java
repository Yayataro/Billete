package com.johanhenriquez.billete;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DBHelper extends SQLiteOpenHelper {
    public static final String DB_NAME = "billete.db";
    public static final int DB_VERSION = 1;

    public DBHelper(Context ctx) { super(ctx, DB_NAME, null, DB_VERSION); }

    @Override public void onCreate(SQLiteDatabase db) {
        db.execSQL(
                "CREATE TABLE movimientos(" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        "tipo TEXT NOT NULL," +           // 'INGRESO' | 'GASTO'
                        "monto REAL NOT NULL," +
                        "categoria TEXT," +
                        "nota TEXT," +
                        "fecha INTEGER NOT NULL," +       // System.currentTimeMillis()
                        "foto_uri TEXT," +                // opcional
                        "lat REAL," +                     // opcional
                        "lon REAL)"                       // opcional
        );
    }

    @Override public void onUpgrade(SQLiteDatabase db, int oldV, int newV) {
        db.execSQL("DROP TABLE IF EXISTS movimientos");
        onCreate(db);
    }
}
// johan Henriquez UnAD
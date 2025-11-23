package com.johanhenriquez.billete;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.util.ArrayList;
import java.util.List;

public class MovimientosRepo {
    private final DBHelper helper;
    public MovimientosRepo(Context c){ helper = new DBHelper(c); }

    public long insertar(String tipo, double monto, String categoria, String nota,
                         Long fechaMs, String fotoUri, Double lat, Double lon){
        SQLiteDatabase db = helper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("tipo", tipo);
        cv.put("monto", monto);
        cv.put("categoria", categoria);
        cv.put("nota", nota);
        cv.put("fecha", fechaMs != null ? fechaMs : System.currentTimeMillis());
        cv.put("foto_uri", fotoUri);
        if (lat != null) cv.put("lat", lat);
        if (lon != null) cv.put("lon", lon);
        return db.insert("movimientos", null, cv);
    }

    public int eliminar(long id){
        return helper.getWritableDatabase()
                .delete("movimientos","id=?", new String[]{String.valueOf(id)});
    }

    public int actualizar(long id, double monto, String categoria, String nota){
        ContentValues cv = new ContentValues();
        cv.put("monto", monto);
        cv.put("categoria", categoria);
        cv.put("nota", nota);
        return helper.getWritableDatabase()
                .update("movimientos", cv, "id=?", new String[]{String.valueOf(id)});
    }

    public double totalPorTipo(String tipo){
        Cursor c = helper.getReadableDatabase().rawQuery(
                "SELECT IFNULL(SUM(monto),0) FROM movimientos WHERE tipo=?",
                new String[]{tipo});
        double total = 0;
        if (c.moveToFirst()) total = c.getDouble(0);
        c.close();
        return total;
    }

    public List<MovimientoItem> listarPorTipo(String tipo){
        Cursor c = helper.getReadableDatabase().rawQuery(
                "SELECT id, monto, categoria, nota, fecha, foto_uri, lat, lon " +
                        "FROM movimientos WHERE tipo=? ORDER BY fecha DESC",
                new String[]{tipo});
        List<MovimientoItem> out = new ArrayList<>();
        while (c.moveToNext()){
            out.add(new MovimientoItem(
                    c.getLong(0), c.getDouble(1), c.getString(2),
                    c.getString(3), c.getLong(4), c.getString(5),
                    c.isNull(6)?null:c.getDouble(6),
                    c.isNull(7)?null:c.getDouble(7)));
        }
        c.close();
        return out;
    }

    public static class MovimientoItem {
        public long id; public double monto; public String categoria; public String nota;
        public long fecha; public String fotoUri; public Double lat; public Double lon;
        public MovimientoItem(long id, double m, String cat, String n, long f, String uri, Double la, Double lo){
            this.id=id; this.monto=m; this.categoria=cat; this.nota=n; this.fecha=f; this.fotoUri=uri; this.lat=la; this.lon=lo;
        }
    }
}

// johan Henriquez unad
// Desrrollo de aplicaciones para movil

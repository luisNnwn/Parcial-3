package com.example.proyecto16_recetario;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import java.util.ArrayList;
import java.util.List;

public class RecipeDao {
    private DBHelper helper;

    public RecipeDao(Context context) {
        helper = new DBHelper(context);
    }

    // Insertar nueva receta
    public long insertar(Receta r) {
        SQLiteDatabase db = helper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("nombre", r.getNombre());
        cv.put("categoria", r.getCategoria());
        cv.put("imagen", r.getImagen());
        cv.put("ingredientes", r.getIngredientes());
        cv.put("pasos", r.getPasos());
        cv.put("favorito", r.getFavorito());
        long id = db.insert("recetas", null, cv);
        db.close();
        return id;
    }

    // Actualizar receta existente
    public int actualizar(Receta r) {
        SQLiteDatabase db = helper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("nombre", r.getNombre());
        cv.put("categoria", r.getCategoria());
        cv.put("imagen", r.getImagen());
        cv.put("ingredientes", r.getIngredientes());
        cv.put("pasos", r.getPasos());
        cv.put("favorito", r.getFavorito());
        int filas = db.update("recetas", cv, "id=?", new String[]{String.valueOf(r.getId())});
        db.close();
        return filas;
    }

    // Eliminar receta
    public int eliminar(long id) {
        SQLiteDatabase db = helper.getWritableDatabase();
        int filas = db.delete("recetas", "id=?", new String[]{String.valueOf(id)});
        db.close();
        return filas;
    }

    // Obtener una receta por ID
    public Receta obtenerPorId(long id) {
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM recetas WHERE id=?", new String[]{String.valueOf(id)});
        Receta r = null;
        if (c.moveToFirst()) {
            r = cursorToRecipe(c);
        }
        c.close();
        db.close();
        return r;
    }

    // Listar todas las recetas
    public List<Receta> listar() {
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM recetas ORDER BY id DESC", null);
        List<Receta> lista = new ArrayList<>();
        while (c.moveToNext()) {
            lista.add(cursorToRecipe(c));
        }
        c.close();
        db.close();
        return lista;
    }

    // Buscar por nombre o id
    public List<Receta> buscar(String texto) {
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM recetas WHERE nombre LIKE ? OR id LIKE ?",
                new String[]{"%" + texto + "%", "%" + texto + "%"});
        List<Receta> lista = new ArrayList<>();
        while (c.moveToNext()) {
            lista.add(cursorToRecipe(c));
        }
        c.close();
        db.close();
        return lista;
    }

    // Filtrar por categoría
    public List<Receta> filtrarPorCategoria(String categoria) {
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM recetas WHERE categoria=?", new String[]{categoria});
        List<Receta> lista = new ArrayList<>();
        while (c.moveToNext()) {
            lista.add(cursorToRecipe(c));
        }
        c.close();
        db.close();
        return lista;
    }

    // Alternar favorito
    public void cambiarFavorito(long id, boolean esFav) {
        SQLiteDatabase db = helper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("favorito", esFav ? 1 : 0);
        db.update("recetas", cv, "id=?", new String[]{String.valueOf(id)});
        db.close();
    }

    public List<Receta> listarFavoritos() {
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM recetas WHERE favorito=1", null);
        List<Receta> lista = new ArrayList<>();
        while (c.moveToNext()) {
            lista.add(cursorToRecipe(c));
        }
        c.close();
        db.close();
        return lista;
    }

    private Receta cursorToRecipe(Cursor c) {
        Receta r = new Receta();
        r.setId(c.getLong(c.getColumnIndexOrThrow("id")));
        r.setNombre(c.getString(c.getColumnIndexOrThrow("nombre")));
        r.setCategoria(c.getString(c.getColumnIndexOrThrow("categoria")));
        r.setImagen(c.getString(c.getColumnIndexOrThrow("imagen")));
        r.setIngredientes(c.getString(c.getColumnIndexOrThrow("ingredientes")));
        r.setPasos(c.getString(c.getColumnIndexOrThrow("pasos")));
        r.setFavorito(c.getInt(c.getColumnIndexOrThrow("favorito")));
        return r;
    }
}

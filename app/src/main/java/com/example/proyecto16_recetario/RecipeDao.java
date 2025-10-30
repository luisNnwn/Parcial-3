package com.example.proyecto16_recetario;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

//Este es el dao

/*Aca hago las operaciones que tratan de interacturar con la base de datos
* , básicamente el CRUD (create, read, update, delete), para buscar, filtrar
* listar las recetas y modificar su favorito*/
public class RecipeDao {

    //instanciamos el herlper que administra la conexion con la bd
    private DBHelper helper;

    private Context context;

    //este es el constructor, solo se inicializa con el contexto
    public RecipeDao(Context context) {
        helper = new DBHelper(context);
    }

    // Acá hacemos la operación INSERT en la base de datos que recibe
    //el objeto receta
    public long insertar(Receta r) {
        //obtenemos una base de datos para escribir en ella
        //para ello instanciamos el objeto db de tipo SQLiteDatabase
        SQLiteDatabase db = helper.getWritableDatabase();
        //Como hemos visto el content values es el lugar para ubicar
        //primeramente los datos que queremos insertar en la bd
        //o sea, las columnas y valores que queremos guardar
        //instanciamos un objeto de ese tipo
        ContentValues cv = new ContentValues();
        //Ahora a través del metodo put
        //insertamos la clave y el valor que queremos guardar
        cv.put("nombre", r.getNombre());
        cv.put("categoria", r.getCategoria());
        cv.put("imagen", r.getImagen());
        cv.put("ingredientes", r.getIngredientes());
        cv.put("pasos", r.getPasos());
        cv.put("favorito", r.getFavorito());
        //controlamos que si se ingrese la información
        long id = db.insert("recetas", null, cv);
        if (id == -1) {
            Toast.makeText(context, "Error al insertar", Toast.LENGTH_SHORT).show();
        }
        //se cierra la base de datos
        db.close();
        return id;
    }

    // metodo para actualizar
    public int actualizar(Receta r) {
        SQLiteDatabase db = helper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("nombre", r.getNombre());
        cv.put("categoria", r.getCategoria());
        cv.put("imagen", r.getImagen());
        cv.put("ingredientes", r.getIngredientes());
        cv.put("pasos", r.getPasos());
        cv.put("favorito", r.getFavorito());
        //Acá hacemos uso del metodo update, le decimos el nombre
        //de la bd, le pasamos el contenido del objeto contentvalues,
        //el id, y finalmente lo que hacemos es que ponemos la condición
        //para que no vaya a actualizar la info en todas las recetas sino
        //solo en el id que es
        int filas = db.update("recetas", cv, "id=?", new String[]{String.valueOf(r.getId())});
        db.close();
        return filas;
    }

    // Eliminar receta por el id especifico
    public int eliminar(long id) {
        SQLiteDatabase db = helper.getWritableDatabase();
        //lo mismo que con el update pero usando el metodo delete
        int filas = db.delete("recetas", "id=?", new String[]{String.valueOf(id)});
        db.close();
        return filas;
    }

    //ESTAS SON LAS CONSULTAS PARA LEER LA INFORMACIÓN


    // Obtener una receta por ID
    public Receta obtenerPorId(long id) {
        SQLiteDatabase db = helper.getReadableDatabase();
        //Acá hacemos la consulta sql para obtener las recetas por id
        //de acuerdo con el id seleccionado
        Cursor c = db.rawQuery("SELECT * FROM recetas WHERE id=?", new String[]{String.valueOf(id)});
        Receta r = null;
        //si existen resultados entonces el cursor que habíamos instanciado
        //se convierte en un objeto receta
        if (c.moveToFirst()) {
            r = cursorToRecipe(c);
        } else {
            Toast.makeText(context, "No hay resultados", Toast.LENGTH_SHORT).show();
        }
        c.close();
        db.close();
        return r;
    }

    // Listar todas las recetas, de la más reciente a la más antigua
    public List<Receta> listar() {
        SQLiteDatabase db = helper.getReadableDatabase();
        //creamos la consulta para obtener todas las recetas con el ORDER BY desc le decimos que
        //las muestre en orden descendente
        Cursor c = db.rawQuery("SELECT * FROM recetas ORDER BY id DESC", null);
        //creamos la lista que se va a mostrar con los objetos receta
        List<Receta> lista = new ArrayList<>();
        //recorremos el cursor y lo metemos en la lista
        while (c.moveToNext()) {
            lista.add(cursorToRecipe(c));
        }
        //cerramos la conexion con la bd
        c.close();
        db.close();
        return lista;
    }

    // Buscar por nombre o id
    public List<Receta> buscar(String texto) {
        SQLiteDatabase db = helper.getReadableDatabase();
        //aca la clave está en usar LIKE dentro de la consulta le decimos que busque
        //en las recetas las instancias en las que coincida el nombre o el id
        Cursor c = db.rawQuery("SELECT * FROM recetas WHERE nombre LIKE ? OR id LIKE ?",
                new String[]{"%" + texto + "%", "%" + texto + "%"});
        List<Receta> lista = new ArrayList<>();
        //recorremos el cursor y lo metemos en la lista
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
        //aca creamos la consulta para filtrar por categoría, el signo de interrogación
        //se va a rremplazar por el valor que se le proporcione al arreglo
        Cursor c = db.rawQuery("SELECT * FROM recetas WHERE categoria=?", new String[]{categoria});
        List<Receta> lista = new ArrayList<>();
        while (c.moveToNext()) {
            lista.add(cursorToRecipe(c));
        }
        //cerramos la conexion con la bd
        c.close();
        db.close();
        return lista;
    }

    // Alternar favorito
    public void cambiarFavorito(long id, boolean esFav) {
        SQLiteDatabase db = helper.getWritableDatabase();
        ContentValues cv = new ContentValues();

        //aca evaluamos si la condicion es verdadera devuelve 1,
        //o sea es favorito, si no 0, no es favorito
        cv.put("favorito", esFav ? 1 : 0);
        //hacemos el update para cambiar el favorito
        db.update("recetas", cv, "id=?", new String[]{String.valueOf(id)});
        db.close();
    }

    //obtenemos todas las recetas que marcamos como favoritas
    public List<Receta> listarFavoritos() {
        SQLiteDatabase db = helper.getReadableDatabase();
        //ahcemos un select solo buscando donde el estado de favorito sea uno
        Cursor c = db.rawQuery("SELECT * FROM recetas WHERE favorito=1", null);
        //creamos la lista que se va a mostrar con los objetos receta
        List<Receta> lista = new ArrayList<>();
        //recorremos el cursor y lo metemos en la lista
        while (c.moveToNext()) {
            lista.add(cursorToRecipe(c));
        }
        c.close();
        db.close();
        return lista;
    }

    //aca lo que hice fue convertir la fila del cursor en un objeto recerta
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

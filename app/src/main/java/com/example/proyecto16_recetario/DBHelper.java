package com.example.proyecto16_recetario;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;


/*Con esta clase:
* - Se crean la base de datos al ejecutar la app por primera vez
* - Se actualiza la estructura si cambia la versión
* - Nos permite acceder al objeto SQLiteDatabase*/
public class DBHelper extends SQLiteOpenHelper {

    //definimos el nombre del archivo donde se va a guardar la bd
    //es una constante
    public static final String DB_NAME = "recetario.db";
    //también tenemos la versión de la base de datos
    //en este caso es solo una versión porque no modifique
    //la estructura de entidades y datos
    public static final int DB_VERSION = 1;


    //constructor
    public DBHelper(Context context) {
        //este constructor contiene solo el nombre de la bd
        //definida y la versión correspondiente
        super(context, DB_NAME, null, DB_VERSION);
    }


    /*Este metodo se ejecuta la primera vez que se crea la base de datos
    * y se ejecuta por primera vez la app. Acá defino la estructura
    * inical (tabla, campos, etc) de la base de datos*/
    @Override
    public void onCreate(SQLiteDatabase db) {
        //creamos la tabla recetas a través de una sentencia SQL
        //en esta tabla se van a almacenar los atributos de la clase
        db.execSQL(
                "CREATE TABLE recetas (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        "nombre TEXT NOT NULL," +
                        "categoria TEXT NOT NULL," +
                        "imagen TEXT," +
                        "ingredientes TEXT," +
                        "pasos TEXT," +
                        "favorito INTEGER DEFAULT 0" +
                        ");"
        );
    }

    /*Este metodo se ejecuta al detectarse un cambio en la versión
    *
    *Pero ahorita solo borra la tabla existente y la vuelve a crear desde cero
    * Esto es importante saberlo por si se cambia la versión de la bd innecesariamente
    * */
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        //se elimina la tabla si ya existe mediante una sentencia sql
        db.execSQL("DROP TABLE IF EXISTS recetas");
        //se crea nuevamente la estructura de la tabla
        onCreate(db);
    }
}


package com.example.proyecto16_recetario;

import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class detalleReceta extends PantallaCompleta {

    private ImageView ivImagen;
    private TextView tvNombre, tvCategoria, tvIngredientes, tvPasos;
    private Button btnFavorito, btnEditar, btnEliminar;
    private RecipeDao dao;
    private Receta receta;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detalle_receta);

        ivImagen = findViewById(R.id.ivImagenDetalle);
        tvNombre = findViewById(R.id.tvNombre);
        tvCategoria = findViewById(R.id.tvCategoria);
        tvIngredientes = findViewById(R.id.tvIngredientes);
        tvPasos = findViewById(R.id.tvPasos);
        btnFavorito = findViewById(R.id.btnFavorito);
        btnEditar = findViewById(R.id.btnEditar);
        btnEliminar = findViewById(R.id.btnEliminar);

        //instanciamos el dao
        dao = new RecipeDao(this);
        //obtenemos el id de la receta que viene del intent
        long id = getIntent().getLongExtra("id_receta", -1);
        //el objeto receta lo obtenemos de la base de datos con el dao
        receta = dao.obtenerPorId(id);
        if (receta == null) finish();

        //mostramos los datos de la receta
        mostrarDatos();

        //con este onclic se maneja el estado favorito o no de la receta
        //y se actualiza en la base de datos
        btnFavorito.setOnClickListener(v -> {
            boolean nuevoEstado = receta.getFavorito() == 0;
            dao.cambiarFavorito(receta.getId(), nuevoEstado);
            receta.setFavorito(nuevoEstado ? 1 : 0);
            actualizarBotonFav();
        });

        //con este onclic se abre la actividad para editar la receta
        btnEditar.setOnClickListener(v -> {
            Intent i = new Intent(this, EditRecipeActivity.class);
            i.putExtra("id_receta", receta.getId());
            startActivity(i);
        });

        //con este onclic se confirma la eliminación de la receta
        btnEliminar.setOnClickListener(v -> confirmarEliminacion());
    }


    @Override
    protected void onResume() {
        super.onResume();
        receta = dao.obtenerPorId(receta.getId());
        mostrarDatos();
    }

    //mostramos los datos de la receta
    private void mostrarDatos() {
        //mostramos la imagen de la receta
        if (receta.getImagen() != null)
            //aca se muestra la imagen de la receta
            //uri viene de la libreria android.net
            //y le pasamos la imagen que viene en el objeto receta
            ivImagen.setImageURI(Uri.parse(receta.getImagen()));
        tvNombre.setText(receta.getNombre());
        tvCategoria.setText("Categoría: " + receta.getCategoria());
        tvIngredientes.setText("Ingredientes:\n" + receta.getIngredientes());
        tvPasos.setText("Pasos:\n" + receta.getPasos());
        actualizarBotonFav();
    }

    //actualizamos el boton favorito
    private void actualizarBotonFav() {
        btnFavorito.setText(receta.getFavorito() == 1 ?
                "Quitar de favoritos" : "Agregar a favoritos");
    }

    //lanzamos un alert dialog para preguntar si la receta se quiere eliminar
    private void confirmarEliminacion() {
        new AlertDialog.Builder(this)
                .setTitle("Eliminar receta")
                .setMessage("¿Seguro que quieres eliminar esta receta?")
                .setPositiveButton("Sí", (dialog, which) -> {
                    dao.eliminar(receta.getId());
                    Toast.makeText(this, "Receta eliminada", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton("No", null)
                .show();
    }

    //metodo para ir hacia la última activity
    public void terminar(View v) {
        Intent intent = new Intent(this, buenProvechoDespedida.class);
        startActivity(intent);
        //overridePendingTransition(R.anim.page_in_right, R.anim.page_out_left);
        //finishAfterTransition();
    }

    //metodo para el boton atras
    public void atras (View v) {
        Intent intent = new Intent(this, listaRecetas.class);
        startActivity(intent);
        finish();
    }


}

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

        dao = new RecipeDao(this);
        long id = getIntent().getLongExtra("id_receta", -1);
        receta = dao.obtenerPorId(id);
        if (receta == null) finish();

        mostrarDatos();

        btnFavorito.setOnClickListener(v -> {
            boolean nuevoEstado = receta.getFavorito() == 0;
            dao.cambiarFavorito(receta.getId(), nuevoEstado);
            receta.setFavorito(nuevoEstado ? 1 : 0);
            actualizarBotonFav();
        });

        btnEditar.setOnClickListener(v -> {
            Intent i = new Intent(this, EditRecipeActivity.class);
            i.putExtra("id_receta", receta.getId());
            startActivity(i);
        });

        btnEliminar.setOnClickListener(v -> confirmarEliminacion());
    }

    @Override
    protected void onResume() {
        super.onResume();
        receta = dao.obtenerPorId(receta.getId());
        mostrarDatos();
    }

    private void mostrarDatos() {
        if (receta.getImagen() != null)
            ivImagen.setImageURI(Uri.parse(receta.getImagen()));
        tvNombre.setText(receta.getNombre());
        tvCategoria.setText("Categoría: " + receta.getCategoria());
        tvIngredientes.setText("Ingredientes:\n" + receta.getIngredientes());
        tvPasos.setText("Pasos:\n" + receta.getPasos());
        actualizarBotonFav();
    }

    private void actualizarBotonFav() {
        btnFavorito.setText(receta.getFavorito() == 1 ?
                "Quitar de favoritos" : "Agregar a favoritos");
    }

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

    public void terminar(View v) {
        Intent intent = new Intent(this, buenProvechoDespedida.class);
        startActivity(intent);
        //overridePendingTransition(R.anim.page_in_right, R.anim.page_out_left);
        //finishAfterTransition();
    }

    public void atras (View v) {
        Intent intent = new Intent(this, listaRecetas.class);
        startActivity(intent);
        finish();
    }


}

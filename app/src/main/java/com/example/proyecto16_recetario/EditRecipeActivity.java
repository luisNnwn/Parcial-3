package com.example.proyecto16_recetario;

import android.content.ContentResolver;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.*;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import java.util.Arrays;
import android.view.View;

public class EditRecipeActivity extends PantallaCompleta {

    private ImageView ivImagen;
    private EditText etNombre, etIngredientes, etPasos;
    private Spinner spCategoria;
    private Button btnGuardar, btnSeleccionarImagen;
    private String imagenUri = null;
    private RecipeDao dao;
    private long idReceta = -1;

    private final ActivityResultLauncher<String> seleccionarImagen =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    try {
                        // Este flag otorga permiso de lectura permanente (clave del fix)
                        final int takeFlags = Intent.FLAG_GRANT_READ_URI_PERMISSION;
                        ContentResolver resolver = getContentResolver();
                        resolver.takePersistableUriPermission(uri, takeFlags);
                    } catch (SecurityException e) {
                        e.printStackTrace();
                    }

                    imagenUri = uri.toString();
                    ivImagen.setImageURI(uri);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_receta);

        ivImagen = findViewById(R.id.ivImagen);
        etNombre = findViewById(R.id.etNombre);
        etIngredientes = findViewById(R.id.etIngredientes);
        etPasos = findViewById(R.id.etPasos);
        spCategoria = findViewById(R.id.spCategoria);
        btnGuardar = findViewById(R.id.btnGuardar);
        btnSeleccionarImagen = findViewById(R.id.btnSeleccionarImagen);

        dao = new RecipeDao(this);

        ArrayAdapter<String> adaptador = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item,
                Arrays.asList("bebida", "postre", "plato_fuerte"));
        spCategoria.setAdapter(adaptador);

        idReceta = getIntent().getLongExtra("id_receta", -1);
        if (idReceta != -1) {
            Receta r = dao.obtenerPorId(idReceta);
            if (r != null) {
                etNombre.setText(r.getNombre());
                etIngredientes.setText(r.getIngredientes());
                etPasos.setText(r.getPasos());
                imagenUri = r.getImagen();
                if (imagenUri != null) {
                    try {
                        ivImagen.setImageURI(Uri.parse(imagenUri));
                    } catch (SecurityException e) {
                        e.printStackTrace();
                    }
                }
                int pos = adaptador.getPosition(r.getCategoria());
                if (pos >= 0) spCategoria.setSelection(pos);
            }
        }

        etPasos.setOnKeyListener((v, keyCode, event) -> {
            if (keyCode == android.view.KeyEvent.KEYCODE_ENTER && event.getAction() == android.view.KeyEvent.ACTION_DOWN) {

                int pos = etPasos.getSelectionStart();
                Editable texto = etPasos.getText();


                texto.insert(pos, "\n✔️ ");
                etPasos.setSelection(pos + 4);
                return true;
            }
            return false;
        });



        btnSeleccionarImagen.setOnClickListener(v -> seleccionarImagen.launch("image/*"));

        btnGuardar.setOnClickListener(v -> guardarReceta());
    }

    private void guardarReceta() {
        String nombre = etNombre.getText().toString().trim();
        String categoria = (String) spCategoria.getSelectedItem();
        String ingredientes = etIngredientes.getText().toString().trim();
        String pasos = etPasos.getText().toString().trim();

        if (nombre.isEmpty()) {
            Toast.makeText(this, "El nombre es obligatorio", Toast.LENGTH_SHORT).show();
            return;
        }

        Receta r = new Receta(idReceta, nombre, categoria, imagenUri, ingredientes, pasos, 0);

        if (idReceta == -1) {
            dao.insertar(r);
            Toast.makeText(this, "Receta agregada correctamente", Toast.LENGTH_SHORT).show();
        } else {
            dao.actualizar(r);
            Toast.makeText(this, "Receta actualizada correctamente", Toast.LENGTH_SHORT).show();
        }

        finish();
    }

    public void volver (View v) {
        Intent intent = new Intent(this, listaRecetas.class);
        startActivity(intent);
        finish();
    }
}

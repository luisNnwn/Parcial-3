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
                        // le damos permiso de leer la uri
                        final int takeFlags = Intent.FLAG_GRANT_READ_URI_PERMISSION;
                        ContentResolver resolver = getContentResolver();
                        resolver.takePersistableUriPermission(uri, takeFlags);
                    } catch (SecurityException e) {
                        e.printStackTrace();
                    }
                    //aca se guarda la uri de la imagen seleccionada
                    imagenUri = uri.toString();
                    //se muestra la imagen en la pantalla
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

        // Configurar el adaptador para el Spinner
        ArrayAdapter<String> adaptador = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item,
                //le decimos las categorias
                Arrays.asList("bebida", "postre", "plato_fuerte"));
        // Configurar el adaptador para el Spinner
        spCategoria.setAdapter(adaptador);


        idReceta = getIntent().getLongExtra("id_receta", -1);
        //validamos que no sea -1
        if (idReceta != -1) {
            //obtenemos la receta
            Receta r = dao.obtenerPorId(idReceta);
            //si no es null, llenamos los campos
            if (r != null) {
                etNombre.setText(r.getNombre());
                etIngredientes.setText(r.getIngredientes());
                etPasos.setText(r.getPasos());
                imagenUri = r.getImagen();
                //si la imagen no es null, la mostramos
                if (imagenUri != null) {
                    try {
                        ivImagen.setImageURI(Uri.parse(imagenUri));
                    } catch (SecurityException e) {
                        e.printStackTrace();
                    }
                }
                //obtenemos la posicion de la categoria
                int pos = adaptador.getPosition(r.getCategoria());
                //si la posicion es mayor a 0, la mostramos
                if (pos >= 0) spCategoria.setSelection(pos);
            }
        }

        //aca tenemos un keylistener
        etPasos.setOnKeyListener((v, keyCode, event) -> {
            //si la tecla enter es presionada y la accion es presionar, agregamos una nueva linea
            if (keyCode == android.view.KeyEvent.KEYCODE_ENTER && event.getAction() == android.view.KeyEvent.ACTION_DOWN) {

                //obtenemos la posicion del cursor
                int pos = etPasos.getSelectionStart();
                //obtenemos el texto
                Editable texto = etPasos.getText();

                //agregamos la nueva linea y el check
                texto.insert(pos, "\n✔️ ");
                //volvemos a la posicion del cursor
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

        //aca se inserta el conetnido de la receta junto con la uri que ya habíamos obtenido
        Receta r = new Receta(idReceta, nombre, categoria, imagenUri, ingredientes, pasos, 0);


        if (idReceta == -1) {
            //si es nueva
            dao.insertar(r);
            Toast.makeText(this, "Receta agregada correctamente", Toast.LENGTH_SHORT).show();
        } else {
            //si se actualiza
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

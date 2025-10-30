package com.example.proyecto16_recetario;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import java.util.List;

public class listaRecetas extends PantallaCompleta {

    private RecipeDao dao;
    private ListView listView;
    private EditText etBuscar;
    private ArrayAdapter<String> adapter;
    private List<Receta> listaActual;

    private Button btnFavs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lista_recetas);

        dao = new RecipeDao(this);
        listView = findViewById(R.id.listView);
        etBuscar = findViewById(R.id.etBuscar);

        Button btnTodas = findViewById(R.id.btnTodas);
        Button btnBebidas = findViewById(R.id.btnBebidas);
        Button btnPostres = findViewById(R.id.btnPostres);
        Button btnPlatos = findViewById(R.id.btnPlatos);
        Button btnAgregar = findViewById(R.id.btnAgregar);
        Button btnFavoritos = findViewById(R.id.btnFavoritos);
        btnFavoritos.setOnClickListener(v -> actualizarLista(dao.listarFavoritos()));


        btnAgregar.setOnClickListener(v -> {
            startActivity(new Intent(this, EditRecipeActivity.class));
        });

        etBuscar.setOnEditorActionListener((v, actionId, event) -> {
            actualizarLista(dao.buscar(etBuscar.getText().toString()));
            return true;
        });

        btnTodas.setOnClickListener(v -> actualizarLista(dao.listar()));
        btnBebidas.setOnClickListener(v -> actualizarLista(dao.filtrarPorCategoria("bebida")));
        btnPostres.setOnClickListener(v -> actualizarLista(dao.filtrarPorCategoria("postre")));
        btnPlatos.setOnClickListener(v -> actualizarLista(dao.filtrarPorCategoria("plato_fuerte")));

        listView.setOnItemClickListener((parent, view, position, id) -> {
            Receta seleccionada = listaActual.get(position);
            Intent i = new Intent(this, detalleReceta.class);
            overridePendingTransition(R.anim.page_in_right, R.anim.page_out_left);
            i.putExtra("id_receta", seleccionada.getId());
            startActivity(i);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        actualizarLista(dao.listar());
    }

    private void actualizarLista(List<Receta> recetas) {
        listaActual = recetas;
        String[] nombres = new String[recetas.size()];
        for (int i = 0; i < recetas.size(); i++) {
            nombres[i] = recetas.get(i).getId() + " - " + recetas.get(i).getNombre();
        }
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, nombres);
        listView.setAdapter(adapter);
    }
}

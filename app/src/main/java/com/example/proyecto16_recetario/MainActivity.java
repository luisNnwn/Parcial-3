package com.example.proyecto16_recetario;

//imports
import android.content.Intent;
import android.os.Bundle;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import android.view.View;
import android.widget.Button;

//esta clase es exclusivamente para la bienvenida
//desde acá se lanza a la segunda activity
//en la que se muestra el listado de las recetas
public class MainActivity extends PantallaCompleta {

    private Button btn_Recetas;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        btn_Recetas = findViewById(R.id.btnRecetas);
        btn_Recetas.setOnClickListener(v -> {
            Intent intent = new Intent(this, listaRecetas.class);
            startActivity(intent);
            //overridePendingTransition(R.anim.page_in_right, R.anim.page_out_left);
            //finishAfterTransition();
        });



        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.frameLayout2), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    public void lanzaActivity2 (View view) {
        Intent intent = new Intent(this, listaRecetas.class);
        startActivity(intent);
        overridePendingTransition(R.anim.page_in_right, R.anim.page_out_left);
        finish();
    }
}




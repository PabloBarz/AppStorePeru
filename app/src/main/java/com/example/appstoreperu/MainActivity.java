package com.example.appstoreperu;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {
    Button btnActivityRegistrarProductos, btnActivityRegistrarMarcas,btnActivityListarProductos;

    private  void loadUI(){
        btnActivityListarProductos = findViewById(R.id.btnActivityListarProductos);
        btnActivityRegistrarMarcas = findViewById(R.id.btnActivityRegistrarMarcas);
        btnActivityRegistrarProductos = findViewById(R.id.btnActivityRegistrarProductos);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            // v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        loadUI();

        btnActivityRegistrarProductos.setOnClickListener(v -> startActivity(new Intent(getApplicationContext(), RegistrarProductos.class)));
        btnActivityListarProductos.setOnClickListener(v -> startActivity(new Intent(getApplicationContext(), ListarProductos.class)));
        btnActivityRegistrarMarcas.setOnClickListener(v -> startActivity(new Intent(getApplicationContext(), RegistrarMarcas.class)));

    }
}
package com.example.appgestion;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.appgestion.modules.clientes.Clientes;
import com.example.appgestion.modules.departamentos.Departamentos;
import com.example.appgestion.modules.publicidad.Publicidad;
import com.example.appgestion.modules.zonas.Zonas;
import com.google.firebase.auth.FirebaseAuth;

public class Dashboard extends AppCompatActivity {

    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_dashboard);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Inicializar Firebase Auth - FORMA ESTÁNDAR PARA JAVA
        auth = FirebaseAuth.getInstance();

        // Configurar los botones
        setupButtonClicks();
    }

    private void setupButtonClicks() {
        // Botón Publicidad
        findViewById(R.id.btn_publicidad).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Dashboard.this, Publicidad.class);
                startActivity(intent);
            }
        });

        // Botón Clientes
        findViewById(R.id.btn_clientes).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Dashboard.this, Clientes.class);
                startActivity(intent);
            }
        });

        // Botón Departamentos
        findViewById(R.id.btn_departamentos).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Dashboard.this, Departamentos.class);
                startActivity(intent);
            }
        });

        // Botón Zonas
        findViewById(R.id.btn_zonas).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Dashboard.this, Zonas.class);
                startActivity(intent);
            }
        });

        // Botón Cerrar Sesión
        findViewById(R.id.btn_cerrar_sesion).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                cerrarSesion();
            }
        });
    }

    private void cerrarSesion() {
        Toast.makeText(this, "Cerrando sesión...", Toast.LENGTH_SHORT).show();

        // Cerrar sesión en Firebase
        auth.signOut();

        // Redirigir al Login
        Intent intent = new Intent(Dashboard.this, MainActivity.class);
        startActivity(intent);
        finish();

        Toast.makeText(this, "Sesión cerrada exitosamente", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onBackPressed() {
        Toast.makeText(this, "Use el botón de cerrar sesión", Toast.LENGTH_SHORT).show();
    }
}
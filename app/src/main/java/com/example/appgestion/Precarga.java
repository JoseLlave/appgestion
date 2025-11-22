package com.example.appgestion;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import androidx.appcompat.app.AppCompatActivity;

public class Precarga extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_precarga); // Esto carga tu diseño XML

        // Temporizador para mostrar la pantalla de precarga por 3 segundos
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
            @Override
            public void run() {
                Intent intent = new Intent(Precarga.this, MainActivity.class);
                startActivity(intent);
                finish(); // Cerrar esta actividad para que no se pueda volver atrás
            }
        }, 3000); // 3000 milisegundos = 3 segundos
    }
}
package com.example.wahacopilot;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Button btnJugar = findViewById(R.id.btnJugar);
        Button btnEjercito = findViewById(R.id.btnEjercito);
        Button btnEstratagemas = findViewById(R.id.btnEstratagemas);
        Button btnCore = findViewById(R.id.btnCore);

        btnJugar.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, JugarActivity.class));
        });

        btnEjercito.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, EjercitoActivity.class));
        });

        btnEstratagemas.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, EstratagemasActivity.class));
        });

        btnCore.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, CoreActivity.class));
        });
    }
}
package com.johanhenriquez.billete;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

public class SelectorBilleteActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_selector_billete);

        // ====== BOTÓN "ME LO ACABÉ DE GANAR" ======
        findViewById(R.id.btnGane).setOnClickListener(v ->
                startActivity(new Intent(this, IngresoActivity.class)));

        // ====== BOTÓN "ME LO ACABÉ DE GASTAR" ======
        findViewById(R.id.btnGaste).setOnClickListener(v ->
                startActivity(new Intent(this, GastoActivity.class)));

        // ====== BOTÓN "VOLVER AL INICIO" ======
        findViewById(R.id.btnVolverInicio).setOnClickListener(v ->
                startActivity(new Intent(this, InicioActivity.class)
                        .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP)));

        // ====== BOTÓN "BACK" DEL HEADER ======
        findViewById(R.id.btnBack).setOnClickListener(v -> {
            // Cierra esta Activity y regresa a la anterior (MainActivity)
            finish();
        });
    }
}
// johan Henriquez UnAD
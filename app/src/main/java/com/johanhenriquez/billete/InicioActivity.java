package com.johanhenriquez.billete;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class InicioActivity extends AppCompatActivity {

    private MovimientosRepo repo;

    @Override
    protected void onCreate(Bundle b){
        super.onCreate(b);
        setContentView(R.layout.activity_inicio);

        repo = new MovimientosRepo(this);

        // listeners
        findViewById(R.id.cardIrSelector).setOnClickListener(v ->
                startActivity(new Intent(this, SelectorBilleteActivity.class)));

        findViewById(R.id.cardIrIngresos).setOnClickListener(v ->
                startActivity(new Intent(this, IngresoActivity.class)));

        findViewById(R.id.cardIrGastos).setOnClickListener(v ->
                startActivity(new Intent(this, GastoActivity.class)));

        Button btnNuevo = findViewById(R.id.btnNuevoRegistro);
        if (btnNuevo != null) btnNuevo.setOnClickListener(v ->
                startActivity(new Intent(this, SelectorBilleteActivity.class)));

        Button btnHist = findViewById(R.id.btnHistorialGastos);
        if (btnHist != null) btnHist.setOnClickListener(v ->
                startActivity(new Intent(this, MisGastosActivity.class)));

        Button btnHistIng = findViewById(R.id.btnHistorialIngresos);
        if (btnHistIng != null) {
            btnHistIng.setOnClickListener(v ->
                    startActivity(new Intent(this, MisIngresosActivity.class)));
        }

        Button btnLogout = findViewById(R.id.btnLogout);
        if (btnLogout != null) btnLogout.setOnClickListener(v -> {
            new SessionManager(this).logout();
            startActivity(new Intent(this, LoginActivity.class)
                    .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK));
            finish();
        });

        // primer cálculo al crear la Activity
        refrescarTotales();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // cada vez que vuelvas a Inicio, recalcula usando SQLite
        refrescarTotales();
    }

    private void refrescarTotales() {
        double totalIngresos = repo.totalPorTipo("INGRESO");
        double totalGastos   = repo.totalPorTipo("GASTO");
        double presupuesto   = totalIngresos - totalGastos;

        ((TextView)findViewById(R.id.txtIngresadoValor))
                .setText(String.format("COP %.0f", totalIngresos));

        ((TextView)findViewById(R.id.txtGastadoValor))
                .setText(String.format("COP %.0f", totalGastos));

        ((TextView)findViewById(R.id.txtPresupuestoValor))
                .setText(String.format("COP %.0f", presupuesto));
    }
}


// Autor: Johan Henriquez – UnAD
// aqui podemos ver la parte del Crud donde lee y calcula el valor total usando calculadora

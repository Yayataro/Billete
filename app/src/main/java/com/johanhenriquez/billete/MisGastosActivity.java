package com.johanhenriquez.billete;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.widget.Button;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class MisGastosActivity extends AppCompatActivity {

    private MovimientosRepo repo;
    private GastosAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mis_gastos);

        // Back del header
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        // Volver al inicio
        Button btnInicio = findViewById(R.id.btnVolverInicio);
        if (btnInicio != null) {
            btnInicio.setOnClickListener(v ->
                    startActivity(new Intent(this, InicioActivity.class)
                            .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
                                    | Intent.FLAG_ACTIVITY_SINGLE_TOP)));
        }

        repo = new MovimientosRepo(this);

        RecyclerView rv = findViewById(R.id.rvGastos);
        rv.setLayoutManager(new LinearLayoutManager(this));

        List<MovimientosRepo.MovimientoItem> data = repo.listarPorTipo("GASTO");

        adapter = new GastosAdapter(data, new GastosAdapter.OnGastoInteraction() {
            @Override
            public void onEditar(MovimientosRepo.MovimientoItem item) {
                mostrarDialogoEditar(item);
            }

            @Override
            public void onEliminar(MovimientosRepo.MovimientoItem item) {
                confirmarEliminar(item);
            }
        });

        rv.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        recargarLista();
    }

    private void recargarLista() {
        if (adapter != null && repo != null) {
            adapter.setData(repo.listarPorTipo("GASTO"));
        }
    }

    private void confirmarEliminar(MovimientosRepo.MovimientoItem item) {
        new AlertDialog.Builder(this)
                .setTitle("Eliminar gasto")
                .setMessage("¿Seguro que deseas eliminar este gasto de COP " + (int)item.monto + "?")
                .setPositiveButton("Eliminar", (d, which) -> {
                    repo.eliminar(item.id);
                    recargarLista();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void mostrarDialogoEditar(MovimientosRepo.MovimientoItem item) {
        LayoutInflater inflater = LayoutInflater.from(this);
        android.view.View vista = inflater.inflate(R.layout.dialog_editar_gasto, null);

        EditText edtMonto = vista.findViewById(R.id.edtMontoEditar);
        EditText edtCategoria = vista.findViewById(R.id.edtCategoriaEditar);
        EditText edtNota = vista.findViewById(R.id.edtNotaEditar);

        // Cargar valores actuales
        edtMonto.setText(String.valueOf(item.monto));
        edtCategoria.setText(item.categoria != null ? item.categoria : "");
        edtNota.setText(item.nota != null ? item.nota : "");

        new AlertDialog.Builder(this)
                .setTitle("Editar gasto")
                .setView(vista)
                .setPositiveButton("Guardar", (d, which) -> {
                    String sMonto = edtMonto.getText().toString().trim();
                    String sCat = edtCategoria.getText().toString().trim();
                    String sNota = edtNota.getText().toString().trim();

                    if (sMonto.isEmpty()) return;

                    double nuevoMonto;
                    try {
                        nuevoMonto = Double.parseDouble(sMonto);
                    } catch (NumberFormatException e) {
                        return;
                    }

                    repo.actualizar(item.id, nuevoMonto, sCat, sNota);
                    recargarLista();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }
}

// johan Henriquez UnAD
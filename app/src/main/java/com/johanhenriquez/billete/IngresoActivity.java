package com.johanhenriquez.billete;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class IngresoActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ingreso);

        // ====== BOTÓN FLECHA ATRÁS DEL HEADER =
        ImageButton btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());  // vuelve a SelectorBilleteActivity
        }

        // ====== SPINNER DE CATEGORÍAS ======
        Spinner spnCategoria1 = findViewById(R.id.spnCategoria1);
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this,
                R.array.categorias_basicas,
                android.R.layout.simple_spinner_item
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnCategoria1.setAdapter(adapter);

        // ====== CAMPOS DE TEXTO ======
        EditText edtCantidad = findViewById(R.id.edtCantidad);
        EditText edtNota     = findViewById(R.id.edtNota);

        // ====== BOTÓN REGISTRAR ======
        Button btnRegistrar = findViewById(R.id.btnregistrar);

        // ====== REPO SQLITE ======
        MovimientosRepo repo = new MovimientosRepo(this);

        btnRegistrar.setOnClickListener(v -> {
            String sCantidad = edtCantidad.getText().toString().trim();

            if (sCantidad.isEmpty()) {
                edtCantidad.setError("Requerido");
                edtCantidad.requestFocus();
                return;
            }

            double monto;
            try {
                monto = Double.parseDouble(sCantidad);
            } catch (NumberFormatException e) {
                edtCantidad.setError("Número inválido");
                edtCantidad.requestFocus();
                return;
            }

            String categoria = spnCategoria1.getSelectedItem().toString();
            String nota      = edtNota.getText().toString().trim();

            // Por no usamos foto
            String fotoUri = null;

            long id = repo.insertar(
                    "INGRESO",
                    monto,
                    categoria,
                    nota,
                    null,       // fecha (null = ahora)
                    fotoUri,
                    null,       // lat
                    null        // lon
            );

            Toast.makeText(
                    this,
                    "Ingreso guardado (id=" + id + ")",
                    Toast.LENGTH_SHORT
            ).show();

            // Después de registrar, volver automáticamente a SelectorBilleteActivity
            finish();   // cierra IngresoActivity y vuelve a la anterior en la pila
        });
    }
}

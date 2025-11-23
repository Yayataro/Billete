package com.johanhenriquez.billete;

import android.Manifest;
import android.location.Location;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;

import java.io.File;

public class GastoActivity extends AppCompatActivity {

    private EditText edtCantidad, edtNota;
    private Spinner spnCategoria;
    private ImageView imgFactura;
    private TextView txtUbicacion;

    // SQLite
    private MovimientosRepo repo;

    // Última ubicación
    private Double ultimaLat = null, ultimaLon = null;

    // Uri real de la foto
    private Uri facturaUri = null;

    // === Cámara: foto a archivo real ===
    private final ActivityResultLauncher<Uri> takePhotoLauncher =
            registerForActivityResult(new ActivityResultContracts.TakePicture(),
                    success -> {
                        if (success && facturaUri != null && imgFactura != null) {
                            // Mostramos miniatura usando la Uri guardada
                            imgFactura.setImageURI(facturaUri);
                        } else {
                            facturaUri = null;
                        }
                    });

    // === Permisos de ubicación ===
    private final ActivityResultLauncher<String[]> reqLocationPerms =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(),
                    r -> getLocationIfPermitted());

    private FusedLocationProviderClient fused;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gasto);

        repo = new MovimientosRepo(this);

        // Header back
        ImageButton btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) btnBack.setOnClickListener(v -> finish());

        // Referencias UI
        edtCantidad   = findViewById(R.id.edtCantidad);
        edtNota       = findViewById(R.id.edtNota);
        spnCategoria  = findViewById(R.id.spnCategoriaGasto);
        imgFactura    = findViewById(R.id.imgFactura);
        txtUbicacion  = findViewById(R.id.txtUbicacion);
        Button btnTomarFoto = findViewById(R.id.btnTomarFoto);
        Button btnUbicacion = findViewById(R.id.btnUbicacion);
        Button btnRegistrar = findViewById(R.id.btnregistrarg);

        // Spinner categorías
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this, R.array.categorias_gasto, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        if (spnCategoria != null) spnCategoria.setAdapter(adapter);

        // Inicializa FusedLocation
        fused = LocationServices.getFusedLocationProviderClient(this);

        // Botón: Tomar foto (archivo real + Uri)
        if (btnTomarFoto != null) {
            btnTomarFoto.setOnClickListener(v -> tomarFotoFactura());
        }

        // Botón: Capturar ubicación
        if (btnUbicacion != null) {
            btnUbicacion.setOnClickListener(v ->
                    reqLocationPerms.launch(new String[]{
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                    })
            );
        }

        // Botón Registrar
        if (btnRegistrar != null) btnRegistrar.setOnClickListener(v -> registrarGasto());
    }

    private void tomarFotoFactura() {
        try {
            File directorio = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
            if (directorio == null) {
                Toast.makeText(this, "No se pudo acceder a Pictures", Toast.LENGTH_SHORT).show();
                return;
            }

            File foto = new File(directorio, "factura_" + System.currentTimeMillis() + ".jpg");

            facturaUri = FileProvider.getUriForFile(
                    this,
                    getPackageName() + ".fileprovider",
                    foto
            );

            takePhotoLauncher.launch(facturaUri);

        } catch (Exception e) {
            facturaUri = null;
            Toast.makeText(this, "Error creando archivo de foto: " + e.getMessage(),
                    Toast.LENGTH_LONG).show();
        }
    }

    private void getLocationIfPermitted() {
        try {
            fused.getLastLocation().addOnSuccessListener(this, (Location loc) -> {
                if (txtUbicacion == null) return;
                if (loc != null) {
                    ultimaLat = loc.getLatitude();
                    ultimaLon = loc.getLongitude();
                    txtUbicacion.setText("Lat: " + ultimaLat + "  Lon: " + ultimaLon);
                } else {
                    txtUbicacion.setText("Ubicación no disponible");
                }
            });
        } catch (SecurityException ignored) {}
    }

    private void registrarGasto() {
        if (edtCantidad == null || spnCategoria == null) return;

        String strCant  = edtCantidad.getText().toString().trim();
        if (strCant.isEmpty()) {
            edtCantidad.setError("Ingresa una cantidad");
            edtCantidad.requestFocus();
            return;
        }

        double cantidad;
        try { cantidad = Double.parseDouble(strCant); }
        catch (NumberFormatException e) {
            edtCantidad.setError("Número inválido");
            edtCantidad.requestFocus();
            return;
        }

        String categoria = (String) spnCategoria.getSelectedItem();
        String nota      = edtNota != null ? edtNota.getText().toString().trim() : "";

        // Convertimos Uri a String para guardar en SQLite
        String fotoUriStr = (facturaUri != null) ? facturaUri.toString() : null;

        long id = repo.insertar(
                "GASTO",
                cantidad,
                categoria,
                nota,
                null,             // fecha -> ahora
                fotoUriStr,       // foto_uri
                ultimaLat,
                ultimaLon
        );

        Toast.makeText(this, "Gasto guardado (id=" + id + ")", Toast.LENGTH_SHORT).show();
        finish();
    }
}


// johan Henriquez UnAD
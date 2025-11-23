package com.johanhenriquez.billete;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class RegistrarActivity extends AppCompatActivity {
    @Override protected void onCreate(Bundle b){
        super.onCreate(b);
        setContentView(R.layout.activity_registrar);

        EditText edtEmail = findViewById(R.id.edtEmailReg);
        EditText edtPwd   = findViewById(R.id.edtPwdReg);

        Button btnCrear = findViewById(R.id.btnCrearCuenta);
        btnCrear.setOnClickListener(v -> {
            String e = edtEmail.getText().toString().trim();
            String p = edtPwd.getText().toString().trim();
            if(e.isEmpty()||p.isEmpty()){ Toast.makeText(this,"Completa los campos",Toast.LENGTH_SHORT).show(); return; }
            Toast.makeText(this,"Cuenta creada",Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, LoginActivity.class)
                    .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP|Intent.FLAG_ACTIVITY_SINGLE_TOP));
            finish();
        });

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
    }
}

// johan Henriquez UnAD

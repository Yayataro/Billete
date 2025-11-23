package com.johanhenriquez.billete;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {
    private EditText edtEmail, edtPwd;
    private SessionManager sm;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_login);

        sm = new SessionManager(this);
        if (sm.isLogged()) { startActivity(new Intent(this, InicioActivity.class)); finish(); return; }

        edtEmail = findViewById(R.id.edtEmail);
        edtPwd   = findViewById(R.id.edtPwd);

        Button btnLogin = findViewById(R.id.btnLogin);
        btnLogin.setOnClickListener(v -> {
            String e = edtEmail.getText().toString().trim();
            String p = edtPwd.getText().toString().trim();
            if (e.isEmpty() || p.isEmpty()) { Toast.makeText(this,"Completa los campos",Toast.LENGTH_SHORT).show(); return; }

            // Demo: acepta email

            sm.login(e);
            startActivity(new Intent(this, InicioActivity.class));
            finish();
        });

        findViewById(R.id.btnIrRegistro).setOnClickListener(v ->
                startActivity(new Intent(this, RegistrarActivity.class)));
    }
}

// johan Henriquez UnAD
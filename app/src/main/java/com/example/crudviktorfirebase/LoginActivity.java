package com.example.crudviktorfirebase;


import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class LoginActivity extends AppCompatActivity {

    // Vistas
    private TextInputEditText etEmail, etPassword;
    private Button btnLogin, btnRegister, btnCerrarSesion, btnIrGoogle;
    private TextView estado;

    // Firebase
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        mAuth = FirebaseAuth.getInstance();

        etEmail         = findViewById(R.id.etEmail);
        etPassword      = findViewById(R.id.etPassword);
        btnLogin        = findViewById(R.id.btnLogin);
        btnRegister     = findViewById(R.id.btnRegister);
        btnCerrarSesion = findViewById(R.id.btnCerrarSesion);
        btnIrGoogle = findViewById(R.id.btnIrGoogle);
        estado        = findViewById(R.id.estado);

        btnLogin.setOnClickListener(v -> login());
        btnRegister.setOnClickListener(v -> registro());
        btnCerrarSesion.setOnClickListener(v -> cerrarSesion());
        btnIrGoogle.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, LogueoGoogleActivity.class);
            startActivity(intent);
        });
    }

    private void registro() {
        String email    = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
            Toast.makeText(this, "Rellena email y contraseña", Toast.LENGTH_SHORT).show();
            return;
        }
        if (password.length() < 6) {
            Toast.makeText(this, "La contraseña debe tener al menos 6 caracteres", Toast.LENGTH_SHORT).show();
            return;
        }

        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(this, "Registro exitoso", Toast.LENGTH_SHORT).show();
                        actualizarEstado(mAuth.getCurrentUser());
                    } else {
                        estado.setText("Error: " + task.getException().getMessage());
                    }
                });
    }

    //  LOGIN
    private void login() {
        String email    = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
            Toast.makeText(this, "Rellena email y contraseña", Toast.LENGTH_SHORT).show();
            return;
        }

        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(this, "Login correcto", Toast.LENGTH_SHORT).show();
                        actualizarEstado(mAuth.getCurrentUser());
                    } else {
                        estado.setText("Error: " + task.getException().getMessage());
                    }
                });
    }


    private void cerrarSesion() {
        mAuth.signOut();
        actualizarEstado(null);
        Toast.makeText(this, "Sesión cerrada", Toast.LENGTH_SHORT).show();
    }

    private void actualizarEstado(FirebaseUser user) {
        if (user != null) {
            estado.setText("Sesión activa: " + user.getEmail());
        } else {
            estado.setText("Sin sesión activa");
        }
    }
}
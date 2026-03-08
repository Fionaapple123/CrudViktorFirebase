package com.example.crudviktorfirebase;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private Button btnIrLogin, btnIrCrud;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        btnIrLogin = findViewById(R.id.btnMainLogin);
        btnIrCrud  = findViewById(R.id.btnMainCrud);

        btnIrLogin.setOnClickListener(v ->
                startActivity(new Intent(this, LoginActivity.class)));

        btnIrCrud.setOnClickListener(v ->
                startActivity(new Intent(this, CrudAlbumsActivity.class)));
    }
}
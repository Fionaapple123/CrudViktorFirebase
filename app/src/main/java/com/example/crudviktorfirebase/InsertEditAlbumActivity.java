package com.example.crudviktorfirebase;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class InsertEditAlbumActivity extends AppCompatActivity {

    private TextInputEditText etIdAlbum, etTitulo, etFecha, etArtistaId, etPortada;
    private Button btnGuardar;

    private DatabaseReference db;
    private Album albumEditar = null; // null = modo inserción
    private boolean esEdicion = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.insert_edit_album);

        // conectar con firebase
        db = FirebaseDatabase.getInstance("https://authfirebaseviktor-default-rtdb.europe-west1.firebasedatabase.app")
                .getReference("Albums");

        etIdAlbum  = findViewById(R.id.etIdAlbum);
        etTitulo   = findViewById(R.id.etTitulo);
        etFecha    = findViewById(R.id.etFecha);
        etArtistaId = findViewById(R.id.etArtistaId);
        etPortada  = findViewById(R.id.etPortada);
        btnGuardar = findViewById(R.id.btnGuardar);

        //si viene un álbum por intent es para editar
        albumEditar = (Album) getIntent().getSerializableExtra("album");

        if (albumEditar != null) {
            esEdicion = true;
            setTitle("Editar álbum");
            etIdAlbum.setText(String.valueOf(albumEditar.getIdAlbum()));
            etIdAlbum.setEnabled(false); // id bloqueado
            etTitulo.setText(albumEditar.getTitulo());
            etFecha.setText(albumEditar.getFechaPublicacion());
            etArtistaId.setText(String.valueOf(albumEditar.getArtistaId()));
            etPortada.setText(albumEditar.getPortada());
        } else {
            // para insertar
            setTitle("Añadir álbum");
        }

        btnGuardar.setOnClickListener(v -> guardar());
    }

    private void guardar() {
        String idStr     = etIdAlbum.getText().toString().trim();
        String titulo    = etTitulo.getText().toString().trim();
        String fecha     = etFecha.getText().toString().trim();
        String artistaStr = etArtistaId.getText().toString().trim();
        String portada   = etPortada.getText().toString().trim();

        if (TextUtils.isEmpty(idStr) || TextUtils.isEmpty(titulo) ||
                TextUtils.isEmpty(fecha) || TextUtils.isEmpty(artistaStr)) {
            Toast.makeText(this, "Rellena todos los campos obligatorios", Toast.LENGTH_SHORT).show();
            return;
        }

        int idAlbum  = Integer.parseInt(idStr);
        int artistaId = Integer.parseInt(artistaStr);

        // crear album y guardarlo en firebase
        Album album = new Album(idAlbum, titulo, fecha, artistaId, portada);

        db.child(String.valueOf(idAlbum)).setValue(album)
                .addOnSuccessListener(unused -> {
                    // guardar también en Room
                    new Thread(() ->
                            AppDatabase.getInstance(this)
                                    .albumDao()
                                    .insertAll(java.util.Collections.singletonList(album))
                    ).start();

                    Toast.makeText(this,
                            esEdicion ? "Álbum actualizado" : "Álbum añadido",
                            Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this,
                                "Error al guardar: " + e.getMessage(),
                                Toast.LENGTH_LONG).show());
    }
}
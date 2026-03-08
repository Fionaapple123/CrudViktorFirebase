package com.example.crudviktorfirebase;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class CrudAlbumsActivity extends AppCompatActivity {

    EditText etBusqueda;
    Button btnBuscar, btnInsertar;
    RecyclerView recyclerView;

    DatabaseReference db;
    List<Album> listaCompleta;
    List<Album> lista;
    AlbumAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.crud_albums);

        etBusqueda  = findViewById(R.id.etBusqueda);
        btnBuscar   = findViewById(R.id.btnBuscar);
        btnInsertar = findViewById(R.id.btnInsertar);
        recyclerView = findViewById(R.id.recyclerViewAlbums);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        listaCompleta = new ArrayList<>();
        lista         = new ArrayList<>();
        adapter       = new AlbumAdapter(lista);
        recyclerView.setAdapter(adapter);

        db = FirebaseDatabase.getInstance("https://authfirebaseviktor-default-rtdb.europe-west1.firebasedatabase.app")
                .getReference("Albums");

        cargarAlbums();

        btnBuscar.setOnClickListener(v -> buscar());

        btnInsertar.setOnClickListener(v ->
                startActivity(new Intent(this, InsertEditAlbumActivity.class)));
    }

    private void cargarAlbums() {
        AppDatabase roomDb = AppDatabase.getInstance(this);

        db.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                listaCompleta.clear();

                for (DataSnapshot ds : snapshot.getChildren()) {
                    Album album = ds.getValue(Album.class);
                    if (album != null) listaCompleta.add(album);
                }

                new Thread(() -> {
                    roomDb.albumDao().deleteAll();
                    roomDb.albumDao().insertAll(listaCompleta);
                }).start();

                lista.clear();
                lista.addAll(listaCompleta);
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                new Thread(() -> {
                    List<Album> locales = roomDb.albumDao().getAll();
                    runOnUiThread(() -> {
                        listaCompleta.clear();
                        listaCompleta.addAll(locales);
                        lista.clear();
                        lista.addAll(listaCompleta);
                        adapter.notifyDataSetChanged();
                    });
                }).start();
            }
        });
    }

    private void buscar() {
        String texto = etBusqueda.getText().toString().toLowerCase();

        if (texto.isEmpty()) {
            lista.clear();
            lista.addAll(listaCompleta);
        } else {
            List<Album> filtrados = new ArrayList<>();
            for (Album album : listaCompleta) {
                if (album.getTitulo().toLowerCase().contains(texto) ||
                        String.valueOf(album.getArtistaId()).contains(texto)) {
                    filtrados.add(album);
                }
            }
            lista.clear();
            lista.addAll(filtrados);
        }

        adapter.notifyDataSetChanged();
    }
}
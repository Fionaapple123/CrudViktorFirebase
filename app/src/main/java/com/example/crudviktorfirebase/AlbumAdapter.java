package com.example.crudviktorfirebase;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.List;

public class AlbumAdapter extends RecyclerView.Adapter<AlbumAdapter.ViewHolder> {

    private List<Album> lista;
    private DatabaseReference db;

    public AlbumAdapter(List<Album> lista) {
        this.lista = lista;
        db = FirebaseDatabase.getInstance("https://authfirebaseviktor-default-rtdb.europe-west1.firebasedatabase.app")
                .getReference("Albums");
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_album, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Album album = lista.get(position);

        holder.tvTitulo.setText(album.getTitulo());
        holder.tvFecha.setText("Fecha: " + album.getFechaPublicacion());
        holder.tvArtista.setText("Artista ID: " + album.getArtistaId());

        // cargar imagen desde URL con Glide
        Glide.with(holder.ivPortada.getContext())
                .load(album.getPortada())
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_menu_report_image)
                .into(holder.ivPortada);

        // Botón eliminar con confirmación
        holder.btnEliminar.setOnClickListener(v -> {
            new AlertDialog.Builder(v.getContext())
                    .setTitle("Eliminar álbum")
                    .setMessage("¿Seguro que quieres borrar \"" + album.getTitulo() + "\"?")
                    .setPositiveButton("Sí", (dialog, which) -> {
                        db.child(String.valueOf(album.getIdAlbum())).removeValue()
                                .addOnSuccessListener(unused -> {
                                    // eliminar también de Room
                                    new Thread(() ->
                                            AppDatabase.getInstance(v.getContext())
                                                    .albumDao()
                                                    .delete(album)
                                    ).start();
                                });
                    })
                    .setNegativeButton("No", null)
                    .show();
        });

        //
        holder.btnEditar.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), InsertEditAlbumActivity.class);
            intent.putExtra("album", album);
            v.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return lista.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitulo, tvFecha, tvArtista;
        Button btnEditar, btnEliminar;
        ImageView ivPortada;

        ViewHolder(View itemView) {
            super(itemView);
            tvTitulo   = itemView.findViewById(R.id.tvTitulo);
            tvFecha    = itemView.findViewById(R.id.tvFecha);
            tvArtista  = itemView.findViewById(R.id.tvArtista);
            btnEditar  = itemView.findViewById(R.id.btnEditar);
            btnEliminar = itemView.findViewById(R.id.btnBorrar);
            ivPortada  = itemView.findViewById(R.id.ivPortada);
        }
    }
}
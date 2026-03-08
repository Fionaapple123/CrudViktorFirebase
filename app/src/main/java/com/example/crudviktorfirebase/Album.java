package com.example.crudviktorfirebase;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.io.Serializable;

@Entity(tableName = "albums")
public class Album implements Serializable {

    @PrimaryKey
    private int idAlbum;
    private String titulo;
    private String fechaPublicacion;
    private int artistaId;
    private String portada;

    public Album() {}

    public Album(int idAlbum, String titulo, String fechaPublicacion, int artistaId, String portada) {
        this.idAlbum = idAlbum;
        this.titulo = titulo;
        this.fechaPublicacion = fechaPublicacion;
        this.artistaId = artistaId;
        this.portada = portada;
    }

    public int getIdAlbum() { return idAlbum; }
    public String getTitulo() { return titulo; }
    public String getFechaPublicacion() { return fechaPublicacion; }
    public int getArtistaId() { return artistaId; }
    public String getPortada() { return portada; }

    public void setIdAlbum(int idAlbum) { this.idAlbum = idAlbum; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public void setFechaPublicacion(String fechaPublicacion) { this.fechaPublicacion = fechaPublicacion; }
    public void setArtistaId(int artistaId) { this.artistaId = artistaId; }
    public void setPortada(String portada) { this.portada = portada; }
}
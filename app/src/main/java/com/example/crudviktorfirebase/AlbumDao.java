package com.example.crudviktorfirebase;


import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

@Dao
public interface AlbumDao {

    // obtener todos los albums
    @Query("SELECT * FROM albums")
    List<Album> getAll();

    // insertar uno o varios (si ya existe lo reemplaza)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<Album> albums);

    // Eliminar un album
    @Delete
    void delete(Album album);

    // Borrar todo
    @Query("DELETE FROM albums")
    void deleteAll();
}
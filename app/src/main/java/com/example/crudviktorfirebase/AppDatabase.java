package com.example.crudviktorfirebase;


import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(entities = {Album.class}, version = 1, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    private static AppDatabase instancia;

    // con esto el resto del codigo puede hacer CRUD
    public abstract AlbumDao albumDao();

    // Singleton — evita múltiples instancias
    public static synchronized AppDatabase getInstance(Context context) {
        if (instancia == null) {
            instancia = Room.databaseBuilder(
                    context.getApplicationContext(),
                    AppDatabase.class,
                    "albums_db"
            ).build();
        }
        return instancia;
    }
}
package com.svalero.apprutasturisticas.db;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;

import com.svalero.apprutasturisticas.domain.PuntoInteres;
import com.svalero.apprutasturisticas.domain.Ruta;
import com.svalero.apprutasturisticas.domain.PuntoLocalEntity;

@Database(entities = {Ruta.class, PuntoInteres.class, PuntoLocalEntity.class}, version = 3, exportSchema = false)
@TypeConverters({Converters.class})
public abstract class AppDatabase extends RoomDatabase {

    public abstract RutaDao rutaDao();
    public abstract PuntoInteresDao puntoInteresDao();
    public abstract PuntoLocalDao puntoLocalDao();

    private static AppDatabase instance;

    public static synchronized AppDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(
                            context.getApplicationContext(),
                            AppDatabase.class,
                            "rutas_database"
                    )
                    .allowMainThreadQueries()
                    .fallbackToDestructiveMigration()
                    .build();
        }
        return instance;
    }
}
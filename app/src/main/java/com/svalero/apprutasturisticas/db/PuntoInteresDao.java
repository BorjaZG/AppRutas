package com.svalero.apprutasturisticas.db;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.svalero.apprutasturisticas.domain.PuntoInteres;

import java.util.List;

@Dao
public interface PuntoInteresDao {

    @Query("SELECT * FROM puntos_interes")
    List<PuntoInteres> getAll();

    @Insert(onConflict = OnConflictStrategy.REPLACE) // Si el ID coincide, actualiza los datos
    void insert(PuntoInteres puntoInteres);

    // Método para insertar una lista entera de golpe (muy útil para la caché)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<PuntoInteres> puntos);

    @Delete
    void delete(PuntoInteres puntoInteres);

    // Para limpiar la caché antes de descargar nuevos
    @Query("DELETE FROM puntos_interes")
    void deleteAll();
}
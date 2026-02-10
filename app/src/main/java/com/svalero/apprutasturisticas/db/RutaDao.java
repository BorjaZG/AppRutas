package com.svalero.apprutasturisticas.db;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import com.svalero.apprutasturisticas.domain.Ruta;
import java.util.List;

@Dao
public interface RutaDao {
    @Query("SELECT * FROM rutas")
    List<Ruta> getAll();

    @Query("SELECT * FROM rutas WHERE id = :id")
    Ruta findById(long id);

    @Insert(onConflict = OnConflictStrategy.REPLACE) // Si ya existe, la actualiza
    void insert(Ruta ruta);

    @Delete
    void delete(Ruta ruta);
}
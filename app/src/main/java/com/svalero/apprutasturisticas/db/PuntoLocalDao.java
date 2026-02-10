package com.svalero.apprutasturisticas.db;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.svalero.apprutasturisticas.domain.PuntoLocalEntity;

import java.util.List;

@Dao
public interface PuntoLocalDao {

    @Query("SELECT * FROM puntos_local ORDER BY id DESC")
    List<PuntoLocalEntity> getAll();

    @Query("SELECT * FROM puntos_local WHERE id = :id")
    PuntoLocalEntity findById(long id);

    @Insert
    long insert(PuntoLocalEntity p);

    @Update
    int update(PuntoLocalEntity p);

    @Delete
    int delete(PuntoLocalEntity p);
}
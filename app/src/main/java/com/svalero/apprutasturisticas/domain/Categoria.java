package com.svalero.apprutasturisticas.domain;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import java.io.Serializable;

@Entity(tableName = "categorias")
public class Categoria implements Serializable {

    @PrimaryKey(autoGenerate = false) // false porque el ID suele venir dado por la API
    private long id;

    private String nombre;
    private String descripcion;
    private String iconoUrl;
    private int ordenPrioridad;
    private boolean activa;
    private float costePromedio;

    // --- Constructor Vacío (Obligatorio para Room/Retrofit) ---
    public Categoria() {
    }

    // --- Constructor Completo ---
    public Categoria(long id, String nombre, String descripcion, String iconoUrl, int ordenPrioridad, boolean activa, float costePromedio) {
        this.id = id;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.iconoUrl = iconoUrl;
        this.ordenPrioridad = ordenPrioridad;
        this.activa = activa;
        this.costePromedio = costePromedio;
    }

    // --- Getters y Setters ---

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getIconoUrl() {
        return iconoUrl;
    }

    public void setIconoUrl(String iconoUrl) {
        this.iconoUrl = iconoUrl;
    }

    public int getOrdenPrioridad() {
        return ordenPrioridad;
    }

    public void setOrdenPrioridad(int ordenPrioridad) {
        this.ordenPrioridad = ordenPrioridad;
    }

    public boolean isActiva() {
        return activa;
    }

    public void setActiva(boolean activa) {
        this.activa = activa;
    }

    public float getCostePromedio() {
        return costePromedio;
    }

    public void setCostePromedio(float costePromedio) {
        this.costePromedio = costePromedio;
    }

    // Método toString() útil para debugging (Logs)
    @Override
    public String toString() {
        return nombre; // Esto ayuda si muestras la categoría en un Spinner o Log
    }
}
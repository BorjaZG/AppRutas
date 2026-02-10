package com.svalero.apprutasturisticas.domain;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import com.google.gson.annotations.SerializedName;

import java.io.Serializable;

@Entity(tableName = "puntos_interes")
public class PuntoInteres implements Serializable {

    @PrimaryKey(autoGenerate = false) // 👈 id viene de la API
    private Long id;

    @ColumnInfo(name = "nombre")
    @SerializedName("nombre")
    private String nombre;

    @SerializedName("latitud")
    private double latitud;

    @SerializedName("longitud")
    private double longitud;

    @SerializedName("puntuacionMedia")
    private float puntuacionMedia;

    @SerializedName("abiertoActualmente")
    private boolean abiertoActualmente;

    @SerializedName("fechaCreacion")
    private String fechaCreacion;

    // ✅ API NUEVA
    @SerializedName("categoriaId")
    private Long categoriaId;

    public PuntoInteres() {}

    // Getters y setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public double getLatitud() { return latitud; }
    public void setLatitud(double latitud) { this.latitud = latitud; }

    public double getLongitud() { return longitud; }
    public void setLongitud(double longitud) { this.longitud = longitud; }

    public float getPuntuacionMedia() { return puntuacionMedia; }
    public void setPuntuacionMedia(float puntuacionMedia) { this.puntuacionMedia = puntuacionMedia; }

    public boolean isAbiertoActualmente() { return abiertoActualmente; }
    public void setAbiertoActualmente(boolean abiertoActualmente) { this.abiertoActualmente = abiertoActualmente; }

    public String getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(String fechaCreacion) { this.fechaCreacion = fechaCreacion; }

    public Long getCategoriaId() { return categoriaId; }
    public void setCategoriaId(Long categoriaId) { this.categoriaId = categoriaId; }
}
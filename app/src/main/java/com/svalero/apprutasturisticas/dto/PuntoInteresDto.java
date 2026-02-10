package com.svalero.apprutasturisticas.dto;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;

public class PuntoInteresDto implements Serializable {

    private long id;
    private String nombre;
    private double latitud;
    private double longitud;

    @SerializedName("puntuacionMedia")
    private float puntuacionMedia;

    @SerializedName("abiertoActualmente")
    private boolean abiertoActualmente;

    @SerializedName("fechaCreacion")
    private String fechaCreacion;

    @SerializedName(value = "categoriaId", alternate = {"categoria_id", "catId"})
    private Long categoriaId;

    public PuntoInteresDto() {}

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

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
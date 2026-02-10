package com.svalero.apprutasturisticas.domain;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

import com.google.gson.annotations.SerializedName;

import java.io.Serializable;
import java.util.List;

@Entity(tableName = "rutas")
public class Ruta implements Serializable {

    @PrimaryKey(autoGenerate = false) // 👈 id viene de la API
    private Long id;

    @SerializedName("titulo")
    private String titulo;

    private String dificultad;

    @SerializedName("distanciaKm")
    private float distanciaKm;

    @SerializedName("duracionMinutos")
    private int duracionMinutos;

    private boolean publica;

    @SerializedName("fechaRealizacion")
    private String fechaRealizacion;

    // ✅ API NUEVA
    @SerializedName("usuarioId")
    private Long usuarioId;

    // ✅ API NUEVA (NECESITA CONVERTER EN ROOM)
    @SerializedName("puntosIds")
    private List<Long> puntosIds;

    public Ruta() {}

    // Getters y Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getDificultad() { return dificultad; }
    public void setDificultad(String dificultad) { this.dificultad = dificultad; }

    public float getDistanciaKm() { return distanciaKm; }
    public void setDistanciaKm(float distanciaKm) { this.distanciaKm = distanciaKm; }

    public int getDuracionMinutos() { return duracionMinutos; }
    public void setDuracionMinutos(int duracionMinutos) { this.duracionMinutos = duracionMinutos; }

    public boolean isPublica() { return publica; }
    public void setPublica(boolean publica) { this.publica = publica; }

    public String getFechaRealizacion() { return fechaRealizacion; }
    public void setFechaRealizacion(String fechaRealizacion) { this.fechaRealizacion = fechaRealizacion; }

    public Long getUsuarioId() { return usuarioId; }
    public void setUsuarioId(Long usuarioId) { this.usuarioId = usuarioId; }

    public List<Long> getPuntosIds() { return puntosIds; }
    public void setPuntosIds(List<Long> puntosIds) { this.puntosIds = puntosIds; }
}
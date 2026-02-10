package com.svalero.apprutasturisticas.dto;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import java.util.List;

public class RutaDto implements Serializable {

    private Long id;
    private String titulo;
    private String dificultad;

    @SerializedName("distanciaKm")
    private Float distanciaKm;

    @SerializedName("duracionMinutos")
    private Integer duracionMinutos;

    private Boolean publica;

    @SerializedName("fechaRealizacion")
    private String fechaRealizacion;

    // ✅ API NUEVA
    private Long usuarioId;

    // ✅ API NUEVA (tabla puente)
    private List<Long> puntosIds;

    public RutaDto() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getDificultad() { return dificultad; }
    public void setDificultad(String dificultad) { this.dificultad = dificultad; }

    public Float getDistanciaKm() { return distanciaKm; }
    public void setDistanciaKm(Float distanciaKm) { this.distanciaKm = distanciaKm; }

    public Integer getDuracionMinutos() { return duracionMinutos; }
    public void setDuracionMinutos(Integer duracionMinutos) { this.duracionMinutos = duracionMinutos; }

    public Boolean getPublica() { return publica; }
    public void setPublica(Boolean publica) { this.publica = publica; }

    public String getFechaRealizacion() { return fechaRealizacion; }
    public void setFechaRealizacion(String fechaRealizacion) { this.fechaRealizacion = fechaRealizacion; }

    public Long getUsuarioId() { return usuarioId; }
    public void setUsuarioId(Long usuarioId) { this.usuarioId = usuarioId; }

    public List<Long> getPuntosIds() { return puntosIds; }
    public void setPuntosIds(List<Long> puntosIds) { this.puntosIds = puntosIds; }
}
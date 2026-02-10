package com.svalero.apprutasturisticas.dto;

import java.io.Serializable;

public class ResenaDto implements Serializable {
    private long id;
    private String comentario;
    private boolean editada;
    private String fechaPublicacion; // "YYYY-MM-DD"
    private int likes;
    private String titulo;
    private int valoracion;
    private Long puntoId;
    private Long usuarioId;

    public ResenaDto() {}

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getComentario() { return comentario; }
    public void setComentario(String comentario) { this.comentario = comentario; }

    public boolean isEditada() { return editada; }
    public void setEditada(boolean editada) { this.editada = editada; }

    public String getFechaPublicacion() { return fechaPublicacion; }
    public void setFechaPublicacion(String fechaPublicacion) { this.fechaPublicacion = fechaPublicacion; }

    public int getLikes() { return likes; }
    public void setLikes(int likes) { this.likes = likes; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public int getValoracion() { return valoracion; }
    public void setValoracion(int valoracion) { this.valoracion = valoracion; }

    public Long getPuntoId() { return puntoId; }
    public void setPuntoId(Long puntoId) { this.puntoId = puntoId; }

    public Long getUsuarioId() { return usuarioId; }
    public void setUsuarioId(Long usuarioId) { this.usuarioId = usuarioId; }
}

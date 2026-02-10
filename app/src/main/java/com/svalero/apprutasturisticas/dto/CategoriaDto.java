package com.svalero.apprutasturisticas.dto;

import java.io.Serializable;


public class CategoriaDto implements Serializable {
    private long id;
    private String nombre;
    private String descripcion;
    private String iconoUrl;
    private int ordenPrioridad;
    private boolean activa;
    private float costePromedio;

    public CategoriaDto() {}

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public String getIconoUrl() { return iconoUrl; }
    public void setIconoUrl(String iconoUrl) { this.iconoUrl = iconoUrl; }

    public int getOrdenPrioridad() { return ordenPrioridad; }
    public void setOrdenPrioridad(int ordenPrioridad) { this.ordenPrioridad = ordenPrioridad; }

    public boolean isActiva() { return activa; }
    public void setActiva(boolean activa) { this.activa = activa; }

    public float getCostePromedio() { return costePromedio; }
    public void setCostePromedio(float costePromedio) { this.costePromedio = costePromedio; }

    @Override
    public String toString() {
        return nombre != null ? nombre : "";
    }
}

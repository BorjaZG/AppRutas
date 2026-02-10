package com.svalero.apprutasturisticas.domain;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "puntos_local")
public class PuntoLocalEntity {

    @PrimaryKey(autoGenerate = true)
    private long id;

    private String nombre;
    private double latitud;
    private double longitud;

    private boolean visitado; // <- CheckBox

    public PuntoLocalEntity() {}

    public PuntoLocalEntity(String nombre, double latitud, double longitud, boolean visitado) {
        this.nombre = nombre;
        this.latitud = latitud;
        this.longitud = longitud;
        this.visitado = visitado;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public double getLatitud() { return latitud; }
    public void setLatitud(double latitud) { this.latitud = latitud; }

    public double getLongitud() { return longitud; }
    public void setLongitud(double longitud) { this.longitud = longitud; }

    public boolean isVisitado() { return visitado; }
    public void setVisitado(boolean visitado) { this.visitado = visitado; }
}
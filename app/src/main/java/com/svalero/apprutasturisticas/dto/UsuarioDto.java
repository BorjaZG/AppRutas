package com.svalero.apprutasturisticas.dto;

import java.io.Serializable;

public class UsuarioDto implements Serializable {
    private long id;
    private String email;
    private boolean esPremium;
    private String fechaRegistro; // "YYYY-MM-DD"
    private int nivelExperiencia;
    private String username;

    // Para POST/PUT tu API necesita password en IN.
    // Tu API NO lo devuelve en OUT, pero a Retrofit no le molesta que exista.
    private String password;

    public UsuarioDto() {}

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public boolean isEsPremium() { return esPremium; }
    public void setEsPremium(boolean esPremium) { this.esPremium = esPremium; }

    public String getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(String fechaRegistro) { this.fechaRegistro = fechaRegistro; }

    public int getNivelExperiencia() { return nivelExperiencia; }
    public void setNivelExperiencia(int nivelExperiencia) { this.nivelExperiencia = nivelExperiencia; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}

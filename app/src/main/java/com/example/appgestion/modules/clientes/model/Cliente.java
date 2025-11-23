// modules/clientes/model/Cliente.java
package com.example.appgestion.modules.clientes.model;

public class Cliente {
    private String codigo;
    private String nombre;
    private String estadoRegistro;

    public Cliente() {
        // Constructor vacío necesario para Firebase
    }

    public Cliente(String codigo, String nombre, String estadoRegistro) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.estadoRegistro = estadoRegistro;
    }

    // Getters y Setters
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getEstadoRegistro() { return estadoRegistro; }
    public void setEstadoRegistro(String estadoRegistro) { this.estadoRegistro = estadoRegistro; }
}
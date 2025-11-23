// modules/publicidad/model/Publicidad.java
package com.example.appgestion.modules.publicidad.model;

public class PublicidadModel {
    private String codigo;
    private String nombre;
    private String clienteCodigo;
    private String clienteNombre;
    private String departamentoCodigo;
    private String departamentoNombre;
    private String zonaCodigo;
    private String zonaNombre;
    private String calleUbicacion;
    private String estadoRegistro;

    public PublicidadModel() {
        // Constructor vacío necesario para Firebase
    }

    public PublicidadModel(String codigo, String nombre, String clienteCodigo, String clienteNombre,
                           String departamentoCodigo, String departamentoNombre, String zonaCodigo,
                           String zonaNombre, String calleUbicacion, String estadoRegistro) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.clienteCodigo = clienteCodigo;
        this.clienteNombre = clienteNombre;
        this.departamentoCodigo = departamentoCodigo;
        this.departamentoNombre = departamentoNombre;
        this.zonaCodigo = zonaCodigo;
        this.zonaNombre = zonaNombre;
        this.calleUbicacion = calleUbicacion;
        this.estadoRegistro = estadoRegistro;
    }

    // Getters y Setters
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getClienteCodigo() { return clienteCodigo; }
    public void setClienteCodigo(String clienteCodigo) { this.clienteCodigo = clienteCodigo; }

    public String getClienteNombre() { return clienteNombre; }
    public void setClienteNombre(String clienteNombre) { this.clienteNombre = clienteNombre; }

    public String getDepartamentoCodigo() { return departamentoCodigo; }
    public void setDepartamentoCodigo(String departamentoCodigo) { this.departamentoCodigo = departamentoCodigo; }

    public String getDepartamentoNombre() { return departamentoNombre; }
    public void setDepartamentoNombre(String departamentoNombre) { this.departamentoNombre = departamentoNombre; }

    public String getZonaCodigo() { return zonaCodigo; }
    public void setZonaCodigo(String zonaCodigo) { this.zonaCodigo = zonaCodigo; }

    public String getZonaNombre() { return zonaNombre; }
    public void setZonaNombre(String zonaNombre) { this.zonaNombre = zonaNombre; }

    public String getCalleUbicacion() { return calleUbicacion; }
    public void setCalleUbicacion(String calleUbicacion) { this.calleUbicacion = calleUbicacion; }

    public String getEstadoRegistro() { return estadoRegistro; }
    public void setEstadoRegistro(String estadoRegistro) { this.estadoRegistro = estadoRegistro; }
}
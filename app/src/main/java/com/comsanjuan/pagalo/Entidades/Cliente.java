package com.comsanjuan.pagalo.Entidades;

public class Cliente {
    private String DocIdentidad;
    private String Nombre;
    private Boolean Seleccionado;

    public Boolean getSeleccionado() {
        return Seleccionado;
    }

    public void setSeleccionado(Boolean seleccionado) {
        Seleccionado = seleccionado;
    }

    public String getDocIdentidad() {
        return DocIdentidad;
    }

    public void setDocIdentidad(String docIdentidad) {
        DocIdentidad = docIdentidad;
    }

    public String getNombre() {
        return Nombre;
    }

    public void setNombre(String nombre) {
        Nombre = nombre;
    }
}

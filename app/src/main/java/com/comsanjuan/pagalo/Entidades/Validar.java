package com.comsanjuan.pagalo.Entidades;

public class Validar {
    private String DocPKID;
    private Double Monto;

    public Validar(String docPKID, Double monto) {
        DocPKID = docPKID;
        Monto = monto;
    }

    public String getDocPKID() {
        return DocPKID;
    }

    public void setDocPKID(String docPKID) {
        DocPKID = docPKID;
    }

    public Double getMonto() {
        return Monto;
    }

    public void setMonto(Double monto) {
        Monto = monto;
    }
}

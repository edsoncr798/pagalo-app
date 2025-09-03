package com.comsanjuan.pagalo.Entidades;

import java.io.Serializable;

public class TipoCargoCobranza implements Serializable {
    private String PKID;
    private String Descripcion;
    private String Codigo;

    public TipoCargoCobranza(String PKID, String descripcion, String codigo) {
        this.PKID = PKID;
        Descripcion = descripcion;
        Codigo = codigo;
    }

    public String getPKID() {
        return PKID;
    }

    public void setPKID(String PKID) {
        this.PKID = PKID;
    }

    public String getDescripcion() {
        return Descripcion;
    }

    public void setDescripcion(String descripcion) {
        Descripcion = descripcion;
    }

    public String getCodigo() {
        return Codigo;
    }

    public void setCodigo(String codigo) {
        Codigo = codigo;
    }
}

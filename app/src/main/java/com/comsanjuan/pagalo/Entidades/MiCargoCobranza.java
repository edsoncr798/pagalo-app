package com.comsanjuan.pagalo.Entidades;

import java.io.Serializable;

public class MiCargoCobranza implements Serializable {
    private String PKID;
    private String NumCp;
    private Double Total;
    private Boolean Cerrado;

    public String getPKID() {
        return PKID;
    }

    public void setPKID(String PKID) {
        this.PKID = PKID;
    }

    public String getNumCp() {
        return NumCp;
    }

    public void setNumCp(String numCp) {
        NumCp = numCp;
    }

    public Double getTotal() {
        return Total;
    }

    public void setTotal(Double total) {
        Total = total;
    }

    public Boolean getCerrado() {
        return Cerrado;
    }

    public void setCerrado(Boolean cerrado) {
        Cerrado = cerrado;
    }
}

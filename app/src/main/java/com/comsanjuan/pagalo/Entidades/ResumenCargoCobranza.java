package com.comsanjuan.pagalo.Entidades;

public class ResumenCargoCobranza {
    private String TipoCargoCobranza;
    private Double MontoTotal;
    private Integer CantidadItem;
    private String ResponsablePKID;

    public ResumenCargoCobranza(String tipoCargoCobranza, Double montoTotal, Integer cantidadItem, String responsablePKID) {
        TipoCargoCobranza = tipoCargoCobranza;
        MontoTotal = montoTotal;
        CantidadItem = cantidadItem;
        ResponsablePKID = responsablePKID;
    }

    public String getResponsablePKID() {
        return ResponsablePKID;
    }

    public void setResponsablePKID(String responsablePKID) {
        ResponsablePKID = responsablePKID;
    }

    public String getTipoCargoCobranza() {
        return TipoCargoCobranza;
    }

    public void setTipoCargoCobranza(String tipoCargoCobranza) {
        TipoCargoCobranza = tipoCargoCobranza;
    }

    public Double getMontoTotal() {
        return MontoTotal;
    }

    public void setMontoTotal(Double montoTotal) {
        MontoTotal = montoTotal;
    }

    public Integer getCantidadItem() {
        return CantidadItem;
    }

    public void setCantidadItem(Integer cantidadItem) {
        CantidadItem = cantidadItem;
    }
}

package com.comsanjuan.pagalo.Entidades;

public class DetalleCargoCobranza {
    private String FechaEmision;
    private String FechaEntrega;
    private String NumeroComprobante;
    private String NombreCliente;
    private String FechaVencimiento;
    private Double Total;
    private Double Saldo;
    private Double MontoCobrado;
    private Double NuevoSaldo;
    private String NumeroRecibo;
    private Integer Dias;

    public Integer getDias() {
        return Dias;
    }

    public void setDias(Integer dias) {
        Dias = dias;
    }

    public String getFechaEmision() {
        return FechaEmision;
    }

    public void setFechaEmision(String fechaEmision) {
        FechaEmision = fechaEmision;
    }

    public String getFechaEntrega() {
        return FechaEntrega;
    }

    public void setFechaEntrega(String fechaEntrega) {
        FechaEntrega = fechaEntrega;
    }

    public String getNumeroComprobante() {
        return NumeroComprobante;
    }

    public void setNumeroComprobante(String numeroComprobante) {
        NumeroComprobante = numeroComprobante;
    }

    public String getNombreCliente() {
        return NombreCliente;
    }

    public void setNombreCliente(String nombreCliente) {
        NombreCliente = nombreCliente;
    }

    public String getFechaVencimiento() {
        return FechaVencimiento;
    }

    public void setFechaVencimiento(String fechaVencimiento) {
        FechaVencimiento = fechaVencimiento;
    }

    public Double getTotal() {
        return Total;
    }

    public void setTotal(Double total) {
        Total = total;
    }

    public Double getSaldo() {
        return Saldo;
    }

    public void setSaldo(Double saldo) {
        Saldo = saldo;
    }

    public Double getMontoCobrado() {
        return MontoCobrado;
    }

    public void setMontoCobrado(Double montoCobrado) {
        MontoCobrado = montoCobrado;
    }

    public Double getNuevoSaldo() {
        return NuevoSaldo;
    }

    public void setNuevoSaldo(Double nuevoSaldo) {
        NuevoSaldo = nuevoSaldo;
    }

    public String getNumeroRecibo() {
        return NumeroRecibo;
    }

    public void setNumeroRecibo(String numeroRecibo) {
        NumeroRecibo = numeroRecibo;
    }
}

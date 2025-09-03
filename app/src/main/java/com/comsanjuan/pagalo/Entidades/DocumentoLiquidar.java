package com.comsanjuan.pagalo.Entidades;

public class DocumentoLiquidar implements java.io.Serializable{
    private String TipoLiquidacion;
    private String DocPKID;
    private String NumCp;
    private Double Total;
    private Double Saldo;
    private String NombreCliente;
    private String NombreResponsable;
    private String ResponsablePKID;
    private String Fecha;
    private String FechaVencimiento;
    private Boolean Seleccionado;
    private String NumeroMedioPago;
    private String NumeroDocumento;
    private Double Monto;
    private String Dias;

    public String getDias() {
        return Dias;
    }

    public void setDias(String dias) {
        Dias = dias;
    }

    public String getNumeroMedioPago() {
        return NumeroMedioPago;
    }

    public void setNumeroMedioPago(String numeroMedioPago) {
        NumeroMedioPago = numeroMedioPago;
    }

    public String getNumeroDocumento() {
        return NumeroDocumento;
    }

    public void setNumeroDocumento(String numeroDocumento) {
        NumeroDocumento = numeroDocumento;
    }

    public String getTipoLiquidacion() {
        return TipoLiquidacion;
    }

    public void setTipoLiquidacion(String tipoLiquidacion) {
        TipoLiquidacion = tipoLiquidacion;
    }

    public Double getMonto() {
        return Monto;
    }

    public void setMonto(Double monto) {
        Monto = monto;
    }

    public Boolean getSeleccionado() {
        return Seleccionado;
    }

    public void setSeleccionado(Boolean seleccionado) {
        Seleccionado = seleccionado;
    }

    public String getDocPKID() {
        return DocPKID;
    }

    public void setDocPKID(String docPKID) {
        DocPKID = docPKID;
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

    public Double getSaldo() {
        return Saldo;
    }

    public void setSaldo(Double saldo) {
        Saldo = saldo;
    }

    public String getNombreCliente() {
        return NombreCliente;
    }

    public void setNombreCliente(String nombreCliente) {
        NombreCliente = nombreCliente;
    }

    public String getNombreResponsable() {
        return NombreResponsable;
    }

    public void setNombreResponsable(String nombreResponsable) {
        NombreResponsable = nombreResponsable;
    }

    public String getResponsablePKID() {
        return ResponsablePKID;
    }

    public void setResponsablePKID(String responsablePKID) {
        ResponsablePKID = responsablePKID;
    }

    public String getFecha() {
        return Fecha;
    }

    public void setFecha(String fecha) {
        Fecha = fecha;
    }

    public String getFechaVencimiento() {
        return FechaVencimiento;
    }

    public void setFechaVencimiento(String fechaVencimiento) {
        FechaVencimiento = fechaVencimiento;
    }
}

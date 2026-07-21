/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Clases;

import java.math.BigDecimal;
import java.sql.Timestamp;

/**
 *
 * @author angeo
 */
public class CVenta {
    private int id;
    private int idCliente;
    private long idUsuario;
    private Timestamp fecha= new java.sql.Timestamp(System.currentTimeMillis());
    private BigDecimal total;
    private boolean descuento;
    private String pago;
    private String comprobante;

    public CVenta() {
    }

    public CVenta(int id, int idCliente, long idUsuario, Timestamp fechaTimestamp, BigDecimal total, boolean descuento, String pago, String comprobante) {
        this.id = id;
        this.idCliente = idCliente;
        this.idUsuario = idUsuario;
        this.total = total;
        this.descuento = descuento;
        this.pago = pago;
        this.comprobante = comprobante;
    }



    public int getId() {
        return id;
    }

    public int getIdCliente() {
        return idCliente;
    }

    public long getIdUsuario() {
        return idUsuario;
    }

    public Timestamp getFecha() {
        return fecha;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public boolean isDescuento() {
        return descuento;
    }

    public String getPago() {
        return pago;
    }

    public String getComprobante() {
        return comprobante;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setIdCliente(int idCliente) {
        this.idCliente = idCliente;
    }

    public void setIdUsuario(long idUsuario) {
        this.idUsuario = idUsuario;
    }

    public void setFecha(Timestamp fecha) {
        this.fecha = fecha;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }

    public void setDescuento(boolean descuento) {
        this.descuento = descuento;
    }

    public void setPago(String pago) {
        this.pago = pago;
    }

    public void setComprobante(String comprobante) {
        this.comprobante = comprobante;
    }


    
    
}

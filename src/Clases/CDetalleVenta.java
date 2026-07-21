/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Clases;

import java.math.BigDecimal;

/**
 *
 * @author angeo
 */
public class CDetalleVenta {
    private int id;
    private int idventa;
    private int idproducto;
    private int cantidad;
    private BigDecimal precio;
    private BigDecimal subtotal;

    public CDetalleVenta() {
    }

    public CDetalleVenta(int id, int idventa, int idproducto, int cantidad, BigDecimal precio, BigDecimal subtotal) {
        this.id = id;
        this.idventa = idventa;
        this.idproducto = idproducto;
        this.cantidad = cantidad;
        this.precio = precio;
        this.subtotal = subtotal;
    }

    public int getId() {
        return id;
    }

    public int getIdventa() {
        return idventa;
    }

    public int getIdproducto() {
        return idproducto;
    }

    public int getCantidad() {
        return cantidad;
    }

    public BigDecimal getPrecio() {
        return precio;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setIdventa(int idventa) {
        this.idventa = idventa;
    }

    public void setIdproducto(int idproducto) {
        this.idproducto = idproducto;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }

    public void setPrecio(BigDecimal precio) {
        this.precio = precio;
    }

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }


    
    
    
}

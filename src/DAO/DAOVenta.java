/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DAO;
import Clases.*;
import java.sql.PreparedStatement;
import java.sql.ResultSet; 
import java.sql.SQLException; 
import java.util.ArrayList;
import java.util.List;
/**
 *
 * @author angeo
 */
public class DAOVenta {
    CConexion conexion = new CConexion();
    ResultSet rs;
    PreparedStatement ps;
    
    public boolean agregarVenta(CVenta venta){
        String sql = "INSERT INTO TVenta (idCliente,idUsuario,fecha,total,descuento,pago,comprobante)"
                + " VALUES (?,?,?,?,?,?,?)";
        try {
            ps = conexion.prepararConsulta(sql);
            ps.setInt(1, venta.getIdCliente());
            ps.setLong(2, venta.getIdUsuario());
            ps.setTimestamp(3, venta.getFecha());
            ps.setBigDecimal(4, venta.getTotal());
            ps.setBoolean(5, venta.isDescuento());
            ps.setString(6, venta.getPago());
            ps.setString(7, venta.getComprobante());
            ps.execute();
            return true;
        } catch (SQLException e) {
            System.out.println(e.toString());
            return false;
        }
    }
}

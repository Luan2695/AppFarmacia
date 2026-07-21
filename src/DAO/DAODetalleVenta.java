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
public class DAODetalleVenta {
    CConexion conexion = new CConexion();
    ResultSet rs;
    PreparedStatement ps;
    
    public boolean agregarDetalleVenta(CDetalleVenta detalleventa){
        String sql = "INSERT INTO TDetalleVenta (idVenta,idProducto,cantidad,precio,subtotal)"
                + " VALUES (?,?,?,?,?)";
        try {
            ps = conexion.prepararConsulta(sql);
            ps.setInt(1, detalleventa.getIdventa());
            ps.setInt(2, detalleventa.getIdproducto());
            ps.setInt(3, detalleventa.getCantidad());
            ps.setBigDecimal(4, detalleventa.getPrecio());
            ps.setBigDecimal(5, detalleventa.getSubtotal());
            ps.execute();
            return true;
        } catch (SQLException e) {
            System.out.println(e.toString());
            return false;
        }
    } 
    public boolean modificarDetalleVenta(CDetalleVenta detalleventa){
       String sql = "UPDATE TDetalleVenta SET cantidad=?, subtotal=? WHERE idDetalle=?";
       try {
           ps = conexion.prepararConsulta(sql);
           ps.setInt(1, detalleventa.getCantidad());
           ps.setBigDecimal(2,detalleventa.getSubtotal());
           ps.setInt(3, detalleventa.getId());
           ps.execute();
           return true;
       } catch (SQLException e) {
           System.out.println(e.toString());
           return false;
       }
    }
    public boolean eliminarDetalleVenta(int codigo) {
        String sql = "DELETE FROM TDetalleVenta WHERE idDetalle = ?";
        try {
            ps = conexion.prepararConsulta(sql);
            ps.setInt(1, codigo);
            ps.execute();
            return true;
        } catch (SQLException e) {
            System.out.println(e.toString());
            return false;
        }
    }
}

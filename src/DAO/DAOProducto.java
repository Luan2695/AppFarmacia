/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DAO;
import Clases.*;
import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet; 
import java.sql.SQLException; 
import java.util.ArrayList;
import java.util.List;
/**
 *
 * @author angeo
 */
public class DAOProducto {
    CConexion conexion = new CConexion();
    ResultSet rs;
    PreparedStatement ps;
    public List listaProductos(){
        List<CProducto> productos = new ArrayList();
        String sql = "SELECT *"
                + " FROM TProducto";
        try {
            rs = conexion.ejecutarConsulta(sql);
            
            while(rs.next()){
                int id = rs.getInt("idProducto");
                String nombre = rs.getString("Nombre");
                String descripcion = rs.getString("Descripcion");
                BigDecimal precio = rs.getBigDecimal("Precio").setScale(2,BigDecimal.ROUND_HALF_UP);
                int stock = rs.getInt("Stock");
                //
                productos.add(new CProducto(id, nombre, descripcion, precio, stock));
            }
        } catch (SQLException e) {
            System.out.println("Error de conexión: " +
                e.getMessage());
        }
        return productos;
    }
    
    public List filtraProductos(String nombre1){
        List<CProducto> productos = new ArrayList();
        String sql = "SELECT *"
                + " FROM TProducto"+ " WHERE nombre=?";
        try {
            ps = conexion.prepararConsulta(sql);
            ps.setString(1,nombre1);
            rs = ps.executeQuery();
            
            while(rs.next()){
                int id = rs.getInt("idProducto");
                String nombre = rs.getString("nombre");
                String descripcion = rs.getString("descripcion");
                BigDecimal precio = rs.getBigDecimal("Precio").setScale(2,BigDecimal.ROUND_HALF_UP);
                int stock = rs.getInt("stock");
                                //
                productos.add(new CProducto(id, nombre, descripcion, precio, stock));
            }
        } catch (SQLException e) {
            System.out.println("Error de conexión: " +
                e.getMessage());
        }
        return productos;
    }
    
    //
    public boolean agregarProducto(CProducto producto){
        String sql = "INSERT INTO TProducto (nombre,descripcion,precio,stock)"
                + " VALUES (?,?,?,?)";
        try {
            ps = conexion.prepararConsulta(sql);
            //ps.setInt(1, producto.getId());
            ps.setString(1, producto.getNombre());
            ps.setString(2, producto.getDescripcion());
            ps.setBigDecimal(3, producto.getPrecio());
            ps.setInt(4, producto.getStock());
            ps.execute();
            return true;
        } catch (SQLException e) {
            System.out.println(e.toString());
            return false;
        }
    }
    
    //
    public boolean modificarProducto(CProducto producto){
       String sql = "UPDATE TProducto SET nombre=?, descripcion=?, precio=?, stock=? WHERE idProducto=?";
       try {
           ps = conexion.prepararConsulta(sql);
           ps.setString(1, producto.getNombre());
           ps.setString(2, producto.getDescripcion());
           ps.setBigDecimal(3, producto.getPrecio());
           ps.setInt(4, producto.getStock());
           ps.setInt(5, producto.getId());
           ps.execute();
           return true;
       } catch (SQLException e) {
           System.out.println(e.toString());
           return false;
       }
    }
    
    //
    public boolean eliminarProducto(int codigo) {
        String sql = "DELETE FROM TProducto WHERE idProducto = ?";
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

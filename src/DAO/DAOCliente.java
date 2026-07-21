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
public class DAOCliente {
    CConexion conexion = new CConexion();
    ResultSet rs;
    PreparedStatement ps;
    public List listaClientes(){
        List<CCliente> clientes = new ArrayList();
        String sql = "SELECT *"
                + " FROM TClientes";
        try {
            rs = conexion.ejecutarConsulta(sql);
            
            while(rs.next()){
                long id = rs.getLong("IdCliente");
                String razonSocial = rs.getString("RazonSocial");
                String tipo = rs.getString("Tipo");
                String direccion = rs.getString("Direccion");
                int telefono = rs.getInt("Telefono");
                String email = rs.getString("Email");
                //
                clientes.add(new CCliente(id, razonSocial, tipo, direccion, telefono,email));
            }
        } catch (SQLException e) {
            System.out.println("Error de conexión: " +
                e.getMessage());
        }
        return clientes;
    }  
    public List filtraClientes(int dni1){
        List<CCliente> clientes = new ArrayList();
        String sql = "SELECT *"
                + " FROM TClientes"+ " WHERE idCliente=?";
        try {
            ps = conexion.prepararConsulta(sql);
            ps.setInt(1,dni1);
            rs = ps.executeQuery();
            
            while(rs.next()){
                int id = rs.getInt("IdCliente");
                String razonSocial = rs.getString("RazonSocial");
                String tipo = rs.getString("Tipo");
                String direccion = rs.getString("Direccion");
                int telefono = rs.getInt("Telefono");
                String email = rs.getString("Email");
                //
                clientes.add(new CCliente(id, razonSocial, tipo, direccion, telefono,email));
            }
        } catch (SQLException e) {
            System.out.println("Error de conexión: " +
                e.getMessage());
        }
        return clientes;
    }
    
    //
    public boolean agregarCliente(CCliente cliente){
        String sql = "INSERT INTO TClientes (idCliente,RazonSocial,Tipo,Direccion,Telefono,Email)"
                + " VALUES (?,?,?,?,?,?)";
        try {
            ps = conexion.prepararConsulta(sql);
            ps.setLong(1, cliente.getId());
            ps.setString(2, cliente.getRazonSocial());
            ps.setString(3, cliente.getTipo());
            ps.setString(4, cliente.getDireccion());
            ps.setInt(5, cliente.getTelefono());
            ps.setString(6, cliente.getEmail());
            ps.execute();
            return true;
        } catch (SQLException e) {
            System.out.println(e.toString());
            return false;
        }
    }
    
    //
    public boolean modificarCliente(CCliente cliente){
       String sql = "UPDATE TClientes SET RazonSocial=?, Tipo=?, Direccion=?, Telefono=?, Email=? WHERE idCliente=?";
       try {
           ps = conexion.prepararConsulta(sql);
           ps.setString(1, cliente.getRazonSocial());
           ps.setString(2, cliente.getTipo());
           ps.setString(3, cliente.getDireccion());
           ps.setInt(4, cliente.getTelefono());
           ps.setString(5, cliente.getEmail());
           ps.setLong(6, cliente.getId());
           ps.execute();
           return true;
       } catch (SQLException e) {
           System.out.println(e.toString());
           return false;
       }
    }
    
    //
    public boolean eliminarUsuario(long codigo) {
        String sql = "DELETE FROM TClientes WHERE idCliente = ?";
        try {
            ps = conexion.prepararConsulta(sql);
            ps.setLong(1, codigo);
            ps.execute();
            return true;
        } catch (SQLException e) {
            System.out.println(e.toString());
            return false;
        }
    }
}

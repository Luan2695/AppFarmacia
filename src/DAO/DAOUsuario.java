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
public class DAOUsuario {
    CConexion conexion = new CConexion();
    ResultSet rs;
    PreparedStatement ps;
    public List listaUsuarios(){
        List<CUsuario> usuarios = new ArrayList();
        String sql = "SELECT *"
                + " FROM TUsuario";
        try {
            rs = conexion.ejecutarConsulta(sql);
            
            while(rs.next()){
                int dni = rs.getInt("dni");
                String nombres = rs.getString("nombres");
                String apellidos = rs.getString("apellidos");
                String usuario = rs.getString("usuario");
                String contrasenia = rs.getString("contrasenia");
                String tipo = rs.getString("tipo");
                //
                usuarios.add(new CUsuario(dni, nombres, apellidos, usuario, contrasenia,tipo));
            }
        } catch (SQLException e) {
            System.out.println("Error de conexión: " +
                e.getMessage());
        }
        return usuarios;
    }
    
    public List filtraUsuarios(int dni1){
        List<CUsuario> usuarios = new ArrayList();
        String sql = "SELECT *"
                + " FROM TUsuario"+ " WHERE dni=?";
        try {
            ps = conexion.prepararConsulta(sql);
            ps.setInt(1,dni1);
            rs = ps.executeQuery();
            
            while(rs.next()){
                int dni = rs.getInt("dni");
                String nombres = rs.getString("nombres");
                String apellidos = rs.getString("apellidos");
                String usuario = rs.getString("usuario");
                String contrasenia = rs.getString("contrasenia");
                String tipo = rs.getString("tipo");
                //
                usuarios.add(new CUsuario(dni, nombres, apellidos, usuario, contrasenia,tipo));
            }
        } catch (SQLException e) {
            System.out.println("Error de conexión: " +
                e.getMessage());
        }
        return usuarios;
    }
    
    //
    public boolean agregarUsuario(CUsuario usuario){
        String sql = "INSERT INTO TUsuario (dni,nombres,apellidos,usuario,contrasenia,tipo)"
                + " VALUES (?,?,?,?,?,?)";
        try {
            ps = conexion.prepararConsulta(sql);
            ps.setInt(1, usuario.getDni());
            ps.setString(2, usuario.getNombres());
            ps.setString(3, usuario.getApellidos());
            ps.setString(4, usuario.getUsuario());
            ps.setString(5, usuario.getContrasenia());
            ps.setString(6, usuario.getTipo());
            ps.execute();
            return true;
        } catch (SQLException e) {
            System.out.println(e.toString());
            return false;
        }
    }
    
    //
    public boolean modificarUsuario(CUsuario usuario){
       String sql = "UPDATE TUsuario SET nombres=?, apellidos=?, usuario=?, contrasenia=?, tipo=? WHERE dni=?";
       try {
           ps = conexion.prepararConsulta(sql);
           ps.setString(1, usuario.getNombres());
           ps.setString(2, usuario.getApellidos());
           ps.setString(3, usuario.getUsuario());
           ps.setString(4, usuario.getContrasenia());
           ps.setString(5, usuario.getTipo());
           ps.setInt(6, usuario.getDni());
           ps.execute();
           return true;
       } catch (SQLException e) {
           System.out.println(e.toString());
           return false;
       }
    }
    
    //
    public boolean eliminarUsuario(int codigo) {
        String sql = "DELETE FROM TUsuario WHERE dni = ?";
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

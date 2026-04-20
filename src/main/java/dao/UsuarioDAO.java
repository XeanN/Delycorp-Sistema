package dao;

import model.Usuario;
import database.Conexion;

import java.sql.*;

public class UsuarioDAO {

    public static Usuario login(String user, String pass) {

        String sql = "SELECT * FROM usuarios WHERE usuario=? AND password=?";

        try (Connection con = Conexion.conectar();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, user);
            ps.setString(2, pass);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return new Usuario(
                        rs.getString("usuario"),
                        rs.getString("password"),
                        rs.getString("rol"));
            }

        } catch (Exception e) {
            System.out.println("Error login: " + e);
        }

        return null;
    }
}
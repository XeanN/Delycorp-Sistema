package dao;

import model.Producto;
import database.Conexion;

import java.sql.*;
import java.util.*;

public class ProductoDAO {

    public static void insertar(Producto p) {

        if (buscar(p.getId()) != null) {
            System.out.println("❌ ID ya existe");
            return;
        }

        String sql = "INSERT INTO productos (id, nombre, marca, precio, stock) VALUES (?, ?, ?, ?, ?)";

        try (Connection con = Conexion.conectar();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, p.getId());
            ps.setString(2, p.getNombre());
            ps.setString(3, p.getMarca());
            ps.setDouble(4, p.getPrecio());
            ps.setInt(5, p.getStock());

            ps.executeUpdate();

        } catch (Exception e) {
            System.out.println("Error insertando: " + e);
        }
    }

    public static List<Producto> listar() {
        List<Producto> lista = new ArrayList<>();

        try (Connection con = Conexion.conectar();
                Statement st = con.createStatement();
                ResultSet rs = st.executeQuery("SELECT * FROM productos ORDER BY id");) {

            while (rs.next()) {
                lista.add(new Producto(
                        rs.getInt("id"),
                        rs.getString("nombre"),
                        rs.getString("marca"),
                        rs.getDouble("precio"),
                        rs.getInt("stock")));
            }

        } catch (Exception e) {
            System.out.println(e);
        }

        return lista;
    }

    public static Producto buscar(int id) {
        try (Connection con = Conexion.conectar();
                PreparedStatement ps = con.prepareStatement("SELECT * FROM productos WHERE id=?")) {

            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return new Producto(
                        rs.getInt("id"),
                        rs.getString("nombre"),
                        rs.getString("marca"),
                        rs.getDouble("precio"),
                        rs.getInt("stock"));
            }

        } catch (Exception e) {
            System.out.println(e);
        }

        return null;
    }

    public static void actualizarStock(int id, int nuevoStock) {

        // 🔥 EVITAR STOCK NEGATIVO
        if (nuevoStock < 0)
            nuevoStock = 0;

        try (Connection con = Conexion.conectar();
                PreparedStatement ps = con.prepareStatement(
                        "UPDATE productos SET stock=? WHERE id=?")) {

            ps.setInt(1, nuevoStock);
            ps.setInt(2, id);
            ps.executeUpdate();

        } catch (Exception e) {
            System.out.println(e);
        }
    }
}
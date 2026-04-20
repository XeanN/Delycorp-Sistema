package dao;

import database.Conexion;
import model.Proveedor;

import java.sql.*;
import java.util.*;

public class ProveedorDAO {

    // 🔹 LISTAR SOLO NOMBRES (ComboBox)
    public static List<String> listarNombres() {

        List<String> lista = new ArrayList<>();

        try (Connection con = Conexion.conectar();
                Statement st = con.createStatement();
                ResultSet rs = st.executeQuery("SELECT nombre FROM proveedores")) {

            while (rs.next()) {
                lista.add(rs.getString("nombre"));
            }

        } catch (Exception e) {
            System.out.println(e);
        }

        return lista;
    }

    // 🔹 OBTENER ID POR NOMBRE
    public static int obtenerId(String nombre) {

        try (Connection con = Conexion.conectar();
                PreparedStatement ps = con.prepareStatement(
                        "SELECT id FROM proveedores WHERE nombre=?")) {

            ps.setString(1, nombre);
            ResultSet rs = ps.executeQuery();

            if (rs.next())
                return rs.getInt("id");

        } catch (Exception e) {
            System.out.println(e);
        }

        return -1;
    }

    // 🔥 LISTAR PROVEEDORES COMPLETOS (ADMIN)
    public static List<Proveedor> listar() {

        List<Proveedor> lista = new ArrayList<>();

        try (Connection con = Conexion.conectar();
                Statement st = con.createStatement();
                ResultSet rs = st.executeQuery("SELECT * FROM proveedores")) {

            while (rs.next()) {
                lista.add(new Proveedor(
                        rs.getInt("id"),
                        rs.getString("nombre"),
                        rs.getString("telefono")));
            }

        } catch (Exception e) {
            System.out.println("Error listando proveedores: " + e);
        }

        return lista;
    }

    // 🔥 INSERTAR PROVEEDOR
    public static void insertar(Proveedor p) {

        String sql = "INSERT INTO proveedores (nombre, telefono) VALUES (?, ?)";

        try (Connection con = Conexion.conectar();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, p.getNombre());
            ps.setString(2, p.getTelefono());

            ps.executeUpdate();

        } catch (Exception e) {
            System.out.println("Error insertando proveedor: " + e);
        }
    }

    // 🔥 ASIGNAR PRODUCTO AL PROVEEDOR
    public static void asignarProducto(int proveedorId, int productoId, double precio) {

        String sql = "INSERT INTO proveedor_producto (proveedor_id, producto_id, precio_compra) VALUES (?, ?, ?)";

        try (Connection con = Conexion.conectar();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, proveedorId);
            ps.setInt(2, productoId);
            ps.setDouble(3, precio);

            ps.executeUpdate();

        } catch (Exception e) {
            System.out.println("Error asignando producto: " + e);
        }
    }

    // 🔹 PRODUCTOS DEL PROVEEDOR
    public static List<Integer> productosPorProveedor(int idProveedor) {

        List<Integer> lista = new ArrayList<>();

        try (Connection con = Conexion.conectar();
                PreparedStatement ps = con.prepareStatement(
                        "SELECT producto_id FROM proveedor_producto WHERE proveedor_id=?")) {

            ps.setInt(1, idProveedor);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                lista.add(rs.getInt("producto_id"));
            }

        } catch (Exception e) {
            System.out.println(e);
        }

        return lista;
    }

    // 🔹 PRECIO DE COMPRA DEL PROVEEDOR
    public static double obtenerPrecio(int proveedorId, int productoId) {

        try (Connection con = Conexion.conectar();
                PreparedStatement ps = con.prepareStatement(
                        "SELECT precio_compra FROM proveedor_producto WHERE proveedor_id=? AND producto_id=?")) {

            ps.setInt(1, proveedorId);
            ps.setInt(2, productoId);

            ResultSet rs = ps.executeQuery();

            if (rs.next())
                return rs.getDouble("precio_compra");

        } catch (Exception e) {
            System.out.println(e);
        }

        return 0;
    }
}
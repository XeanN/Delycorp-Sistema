package dao;

import database.Conexion;
import model.Producto;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CompraDAO {

    // 🔥 REGISTRAR COMPRA
    public static void registrarCompra(int productoId, int proveedorId, int cantidad, double precio) {

        String sql = "INSERT INTO compras (producto_id, proveedor_id, cantidad, precio_compra) VALUES (?, ?, ?, ?)";

        try (Connection con = Conexion.conectar();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, productoId);
            ps.setInt(2, proveedorId);
            ps.setInt(3, cantidad);
            ps.setDouble(4, precio);

            ps.executeUpdate();

            // 🔥 ACTUALIZA STOCK
            Producto p = ProductoDAO.buscar(productoId);
            int nuevoStock = p.getStock() + cantidad;
            ProductoDAO.actualizarStock(productoId, nuevoStock);

        } catch (Exception e) {
            System.out.println("Error al registrar compra: " + e);
        }
    }

    // 🔥 NUEVO MÉTODO: LISTAR COMPRAS
    public static List<Object[]> listar() {

        List<Object[]> lista = new ArrayList<>();

        String sql = "SELECT c.id, p.nombre, pr.nombre, c.cantidad, c.precio_compra, c.fecha " +
                "FROM compras c " +
                "JOIN productos p ON c.producto_id = p.id " +
                "JOIN proveedores pr ON c.proveedor_id = pr.id " +
                "ORDER BY c.id DESC";

        try (Connection con = Conexion.conectar();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                lista.add(new Object[] {
                        rs.getInt(1), // ID compra
                        rs.getString(2), // Producto
                        rs.getString(3), // Proveedor
                        rs.getInt(4), // Cantidad
                        rs.getDouble(5), // Precio
                        rs.getTimestamp(6) // Fecha
                });
            }

        } catch (Exception e) {
            System.out.println("Error listando compras: " + e);
        }

        return lista;
    }
}
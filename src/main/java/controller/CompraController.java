package controller;

import dao.ProductoDAO;
import model.Producto;

public class CompraController {

    public void comprar(int idProducto, int cantidad) {

        Producto p = ProductoDAO.buscar(idProducto);

        if (p != null) {

            int nuevoStock = p.getStock() + cantidad;

            ProductoDAO.actualizarStock(idProducto, nuevoStock);

            System.out.println("✅ Compra realizada. Nuevo stock: " + nuevoStock);

        } else {
            System.out.println("❌ Producto no encontrado");
        }
    }
}
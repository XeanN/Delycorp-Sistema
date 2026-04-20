package controller;

import dao.ProductoDAO;
import model.Producto;

import java.util.List;

public class InventarioController {

    public void agregarProducto(Producto p) {
        ProductoDAO.insertar(p);
    }

    public List<Producto> listar() {
        return ProductoDAO.listar();
    }
}
package view;

import controller.InventarioController;
import model.Producto;

public class InventarioView {

    private InventarioController controller = new InventarioController();

    public void mostrarProductos() {
        System.out.println("\n--- INVENTARIO ---");

        for (Producto p : controller.listar()) {
            System.out.println("ID: " + p.getId() +
                    " | " + p.getNombre() +
                    " | Stock: " + p.getStock());
        }
    }
}
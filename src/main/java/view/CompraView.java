package view;

import controller.InventarioController;
import dao.CompraDAO;
import dao.ProveedorDAO;
import model.Producto;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.ArrayList;
import java.util.*;

public class CompraView extends JFrame {

    JTable tablaProductos;
    DefaultTableModel modeloProductos;

    JComboBox<String> comboProveedores;
    JTextField txtCantidad;
    JLabel lblPrecio;

    InventarioController inv = new InventarioController();

    public CompraView() {

        setTitle("DELYCORP - Compras");
        setSize(800, 500);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        modeloProductos = new DefaultTableModel();
        modeloProductos.addColumn("ID");
        modeloProductos.addColumn("Producto");
        modeloProductos.addColumn("Precio");
        modeloProductos.addColumn("Stock");

        tablaProductos = new JTable(modeloProductos);
        add(new JScrollPane(tablaProductos), BorderLayout.CENTER);

        JPanel panel = new JPanel();

        comboProveedores = new JComboBox<>();
        txtCantidad = new JTextField("1", 5);
        lblPrecio = new JLabel("Precio: S/ 0.00");

        JButton btnComprar = new JButton("Comprar");

        // 🔥 BOTÓN VOLVER
        JButton btnVolver = new JButton("Cerrar Sesión");
        btnVolver.setBackground(Color.DARK_GRAY);
        btnVolver.setForeground(Color.WHITE);
        btnVolver.setFocusPainted(false);
        btnVolver.setFont(new Font("Segoe UI", Font.BOLD, 12));

        panel.add(new JLabel("Proveedor:"));
        panel.add(comboProveedores);
        panel.add(new JLabel("Cantidad:"));
        panel.add(txtCantidad);
        panel.add(lblPrecio);
        panel.add(btnComprar);
        panel.add(btnVolver); // 🔥 agregado

        add(panel, BorderLayout.SOUTH);

        comboProveedores.addActionListener(e -> cargarProductos());
        tablaProductos.getSelectionModel().addListSelectionListener(e -> actualizarPrecio());
        btnComprar.addActionListener(e -> comprar());

        // 🔥 EVENTO VOLVER AL LOGIN
        btnVolver.addActionListener(e -> {
            new LoginView().setVisible(true);
            dispose();
        });

        cargarProveedores();
    }

    private void cargarProveedores() {

        for (String p : ProveedorDAO.listarNombres()) {
            comboProveedores.addItem(p);
        }

        cargarProductos();
    }

    private void cargarProductos() {

        modeloProductos.setRowCount(0);

        String proveedor = comboProveedores.getSelectedItem().toString();
        int idProveedor = ProveedorDAO.obtenerId(proveedor);

        List<Integer> productos = ProveedorDAO.productosPorProveedor(idProveedor);

        for (Producto p : inv.listar()) {
            if (productos.contains(p.getId())) {
                modeloProductos.addRow(new Object[] {
                        p.getId(),
                        p.getNombre(),
                        p.getPrecio(),
                        p.getStock()
                });
            }
        }
    }

    private double calcularPrecio(double base, String proveedor) {

        switch (proveedor) {
            case "Distribuidora Lima":
                return base * 0.90;
            case "Importaciones Dulces SAC":
                return base * 0.85;
            case "Mayorista Candy Peru":
                return base * 0.92;
            default:
                return base;
        }
    }

    private void actualizarPrecio() {

        int fila = tablaProductos.getSelectedRow();
        if (fila == -1)
            return;

        int idProducto = Integer.parseInt(modeloProductos.getValueAt(fila, 0).toString());

        String proveedor = comboProveedores.getSelectedItem().toString();
        int idProveedor = ProveedorDAO.obtenerId(proveedor);

        double precio = ProveedorDAO.obtenerPrecio(idProveedor, idProducto);

        lblPrecio.setText("Precio: S/ " + String.format("%.2f", precio));
    }

    private void comprar() {

        int fila = tablaProductos.getSelectedRow();

        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Selecciona producto");
            return;
        }

        try {

            int id = Integer.parseInt(modeloProductos.getValueAt(fila, 0).toString());
            String nombre = modeloProductos.getValueAt(fila, 1).toString();

            int cantidad = Integer.parseInt(txtCantidad.getText());

            if (cantidad <= 0) {
                JOptionPane.showMessageDialog(this, "Cantidad inválida");
                return;
            }

            String proveedor = comboProveedores.getSelectedItem().toString();
            int idProveedor = ProveedorDAO.obtenerId(proveedor);

            double precioUnitario = ProveedorDAO.obtenerPrecio(idProveedor, id);
            double total = precioUnitario * cantidad;

            // 🧾 TICKET BONITO
            StringBuilder html = new StringBuilder();

            html.append("<html><body style='font-family:Segoe UI; width:300px;'>");

            html.append("<div style='text-align:center;'>");
            html.append("<h2>DELYCORP</h2>");
            html.append("<p>COMPROBANTE DE COMPRA</p>");
            html.append("</div>");

            html.append("<hr>");

            html.append("<p><b>Proveedor:</b> ").append(proveedor).append("</p>");
            html.append("<p><b>Producto:</b> ").append(nombre).append("</p>");
            html.append("<p><b>Cantidad:</b> ").append(cantidad).append("</p>");
            html.append("<p><b>Precio Unitario:</b> S/ ").append(String.format("%.2f", precioUnitario)).append("</p>");

            html.append("<hr>");

            html.append("<h3>Total: S/ ").append(String.format("%.2f", total)).append("</h3>");

            html.append("<hr>");
            html.append("<p style='text-align:center;'>Compra registrada correctamente</p>");

            html.append("</body></html>");

            // 🔥 MOSTRAR ANTES DE GUARDAR
            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    new JLabel(html.toString()),
                    "Confirmar Compra",
                    JOptionPane.OK_CANCEL_OPTION);

            if (confirm != JOptionPane.OK_OPTION)
                return;

            // 🔥 GUARDAR EN BD
            CompraDAO.registrarCompra(id, idProveedor, cantidad, precioUnitario);

            JOptionPane.showMessageDialog(this, "Compra realizada con éxito");

            cargarProductos();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error en la compra");
        }
    }
}
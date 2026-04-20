package view;

import controller.*;
import dao.ProductoDAO;
import model.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainView extends JFrame {

    JTable tablaProductos, tablaCarrito;
    DefaultTableModel modeloProductos, modeloCarrito;

    JTextField txtCantidad;
    JLabel lblSubtotal, lblImpuesto, lblTotal;

    InventarioController inv = new InventarioController();

    public MainView() {

        setTitle("DELYCORP - Sistema de Ventas");
        setSize(800, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        setLocationRelativeTo(null);

        Color primario = new Color(52, 152, 219);

        JPanel panelSuperior = new JPanel(new BorderLayout());

        JLabel titulo = new JLabel("DELYCORP", SwingConstants.CENTER);
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titulo.setForeground(primario);
        titulo.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

        panelSuperior.add(titulo, BorderLayout.NORTH);

        JPanel panelTop = new JPanel(new BorderLayout());
        panelTop.setBorder(BorderFactory.createTitledBorder("Productos Disponibles"));
        panelTop.setPreferredSize(new Dimension(800, 220));

        modeloProductos = new DefaultTableModel();
        modeloProductos.addColumn("ID");
        modeloProductos.addColumn("Producto");
        modeloProductos.addColumn("Precio");
        modeloProductos.addColumn("Stock");

        tablaProductos = new JTable(modeloProductos);
        tablaProductos.setRowHeight(25);

        panelTop.add(new JScrollPane(tablaProductos), BorderLayout.CENTER);

        JPanel panelAccion = new JPanel();
        panelAccion.add(new JLabel("Cantidad:"));

        txtCantidad = new JTextField("1", 5);
        panelAccion.add(txtCantidad);

        JButton btnAgregar = new JButton("Agregar");
        btnAgregar.setBackground(primario);
        btnAgregar.setForeground(Color.WHITE);

        panelAccion.add(btnAgregar);
        panelTop.add(panelAccion, BorderLayout.SOUTH);

        panelSuperior.add(panelTop, BorderLayout.CENTER);
        add(panelSuperior, BorderLayout.NORTH);

        JPanel panelCarrito = new JPanel(new BorderLayout());
        panelCarrito.setBorder(BorderFactory.createTitledBorder("Carrito de Compras"));

        modeloCarrito = new DefaultTableModel();
        modeloCarrito.addColumn("Producto");
        modeloCarrito.addColumn("Precio");
        modeloCarrito.addColumn("Cantidad");
        modeloCarrito.addColumn("Subtotal");

        tablaCarrito = new JTable(modeloCarrito);
        tablaCarrito.setRowHeight(25);

        panelCarrito.add(new JScrollPane(tablaCarrito), BorderLayout.CENTER);

        JButton btnEliminar = new JButton("Eliminar");
        btnEliminar.setBackground(Color.RED);
        btnEliminar.setForeground(Color.WHITE);
        panelCarrito.add(btnEliminar, BorderLayout.NORTH);

        JPanel contenedorSur = new JPanel(new BorderLayout());

        JPanel panelTotales = new JPanel(new GridLayout(3, 2, 5, 5));

        panelTotales.add(new JLabel("Subtotal:"));
        lblSubtotal = new JLabel("0.00");

        panelTotales.add(lblSubtotal);

        panelTotales.add(new JLabel("IGV (18%):"));
        lblImpuesto = new JLabel("0.00");

        panelTotales.add(lblImpuesto);

        panelTotales.add(new JLabel("TOTAL:"));
        lblTotal = new JLabel("0.00");
        lblTotal.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTotal.setForeground(new Color(192, 57, 43));

        panelTotales.add(lblTotal);

        contenedorSur.add(panelTotales, BorderLayout.CENTER);

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        JButton btnVaciar = new JButton("Vaciar");
        JButton btnComprar = new JButton("Terminar Compra");
        JButton btnVolver = new JButton("Cerrar Sesión");

        btnVaciar.setBackground(Color.GRAY);
        btnVaciar.setForeground(Color.WHITE);

        btnComprar.setBackground(new Color(39, 174, 96));
        btnComprar.setForeground(Color.WHITE);

        btnVolver.setBackground(Color.DARK_GRAY);
        btnVolver.setForeground(Color.WHITE);

        panelBotones.add(btnVaciar);
        panelBotones.add(btnComprar);
        panelBotones.add(btnVolver);

        contenedorSur.add(panelBotones, BorderLayout.SOUTH);

        panelCarrito.add(contenedorSur, BorderLayout.SOUTH);
        add(panelCarrito, BorderLayout.CENTER);

        btnAgregar.addActionListener(e -> agregarAlCarrito());
        btnEliminar.addActionListener(e -> eliminarProducto());
        btnVaciar.addActionListener(e -> vaciarCarrito());
        btnComprar.addActionListener(e -> generarTicket());

        btnVolver.addActionListener(e -> {
            new LoginView().setVisible(true);
            dispose();
        });

        cargarProductos();
    }

    private void cargarProductos() {
        modeloProductos.setRowCount(0);
        for (Producto p : inv.listar()) {
            modeloProductos.addRow(new Object[] {
                    p.getId(), p.getNombre(), p.getPrecio(), p.getStock()
            });
        }
    }

    private void agregarAlCarrito() {
        int fila = tablaProductos.getSelectedRow();

        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Selecciona un producto");
            return;
        }

        try {
            String nombre = (String) modeloProductos.getValueAt(fila, 1);
            double precio = (double) modeloProductos.getValueAt(fila, 2);
            int stock = (int) modeloProductos.getValueAt(fila, 3);
            int cantidad = Integer.parseInt(txtCantidad.getText());

            if (cantidad <= 0 || cantidad > stock) {
                JOptionPane.showMessageDialog(this, "Cantidad inválida");
                return;
            }

            boolean encontrado = false;

            for (int i = 0; i < modeloCarrito.getRowCount(); i++) {
                if (modeloCarrito.getValueAt(i, 0).equals(nombre)) {

                    int cantActual = (int) modeloCarrito.getValueAt(i, 2);
                    int stockReal = stock + cantActual;

                    if (cantActual + cantidad > stockReal) {
                        JOptionPane.showMessageDialog(this, "Supera el stock disponible");
                        return;
                    }

                    int nuevaCantidad = cantActual + cantidad;
                    modeloCarrito.setValueAt(nuevaCantidad, i, 2);
                    modeloCarrito.setValueAt(precio * nuevaCantidad, i, 3);

                    encontrado = true;
                    break;
                }
            }

            if (!encontrado) {
                modeloCarrito.addRow(new Object[] {
                        nombre, precio, cantidad, precio * cantidad
                });
            }

            modeloProductos.setValueAt(stock - cantidad, fila, 3);
            actualizarTotales();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error");
        }
    }

    private void eliminarProducto() {

        int fila = tablaCarrito.getSelectedRow();

        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Selecciona un producto");
            return;
        }

        String nombre = (String) modeloCarrito.getValueAt(fila, 0);
        int cantidad = (int) modeloCarrito.getValueAt(fila, 2);

        for (int i = 0; i < modeloProductos.getRowCount(); i++) {
            if (modeloProductos.getValueAt(i, 1).equals(nombre)) {
                int stock = (int) modeloProductos.getValueAt(i, 3);
                modeloProductos.setValueAt(stock + cantidad, i, 3);
                break;
            }
        }

        modeloCarrito.removeRow(fila);
        actualizarTotales();
    }

    private void vaciarCarrito() {

        for (int i = 0; i < modeloCarrito.getRowCount(); i++) {

            String nombre = (String) modeloCarrito.getValueAt(i, 0);
            int cantidad = (int) modeloCarrito.getValueAt(i, 2);

            for (int j = 0; j < modeloProductos.getRowCount(); j++) {

                if (modeloProductos.getValueAt(j, 1).equals(nombre)) {

                    int stock = (int) modeloProductos.getValueAt(j, 3);
                    modeloProductos.setValueAt(stock + cantidad, j, 3);
                    break;
                }
            }
        }

        modeloCarrito.setRowCount(0);
        actualizarTotales();
    }

    private void generarTicket() {

        if (modeloCarrito.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Debe agregar productos");
            return;
        }

        try {

            String fecha = new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm")
                    .format(new java.util.Date());

            StringBuilder html = new StringBuilder();

            html.append("<html><body style='font-family:monospace; width:300px;'>");
            html.append("<div style='text-align:center;'>");
            html.append("<h2>DELYCORP</h2>");
            html.append("<p>").append(fecha).append("</p>");
            html.append("</div><hr>");

            for (int i = 0; i < modeloCarrito.getRowCount(); i++) {

                String nombre = modeloCarrito.getValueAt(i, 0).toString();
                int cantidad = Integer.parseInt(modeloCarrito.getValueAt(i, 2).toString());
                double subtotal = Double.parseDouble(modeloCarrito.getValueAt(i, 3).toString());

                html.append("<p>")
                        .append(nombre)
                        .append(" x")
                        .append(cantidad)
                        .append(" - S/")
                        .append(String.format("%.2f", subtotal))
                        .append("</p>");
            }

            html.append("<hr>");
            html.append("<p>Subtotal: S/ ").append(lblSubtotal.getText()).append("</p>");
            html.append("<p>IGV: S/ ").append(lblImpuesto.getText()).append("</p>");
            html.append("<h3>Total: S/ ").append(lblTotal.getText()).append("</h3>");
            html.append("<hr><div style='text-align:center;'>Gracias por su compra</div>");
            html.append("</body></html>");

            JOptionPane.showMessageDialog(
                    this,
                    html.toString(),
                    "Ticket de Compra",
                    JOptionPane.INFORMATION_MESSAGE);

            for (int i = 0; i < modeloCarrito.getRowCount(); i++) {

                String nombre = modeloCarrito.getValueAt(i, 0).toString();
                int cantidad = Integer.parseInt(modeloCarrito.getValueAt(i, 2).toString());

                int id = -1;

                for (int j = 0; j < modeloProductos.getRowCount(); j++) {

                    if (modeloProductos.getValueAt(j, 1).toString().equals(nombre)) {
                        id = Integer.parseInt(modeloProductos.getValueAt(j, 0).toString());
                        break;
                    }
                }

                if (id != -1) {

                    Producto p = ProductoDAO.buscar(id);

                    if (p != null) {
                        int nuevoStock = p.getStock() - cantidad;

                        if (nuevoStock < 0)
                            nuevoStock = 0;

                        ProductoDAO.actualizarStock(id, nuevoStock);
                    }
                }
            }

            modeloCarrito.setRowCount(0);
            actualizarTotales();

            cargarProductos();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    private void actualizarTotales() {

        double subtotal = 0;

        for (int i = 0; i < modeloCarrito.getRowCount(); i++) {
            subtotal += (double) modeloCarrito.getValueAt(i, 3);
        }

        double impuesto = subtotal * 0.18;
        double total = subtotal + impuesto;

        lblSubtotal.setText(String.format("%.2f", subtotal));
        lblImpuesto.setText(String.format("%.2f", impuesto));
        lblTotal.setText(String.format("%.2f", total));
    }

    private void ordenarPorId() {

        java.util.List<Object[]> filas = new ArrayList<>();

        for (int i = 0; i < modeloProductos.getRowCount(); i++) {
            filas.add(new Object[] {
                    modeloProductos.getValueAt(i, 0),
                    modeloProductos.getValueAt(i, 1),
                    modeloProductos.getValueAt(i, 2),
                    modeloProductos.getValueAt(i, 3)
            });
        }

        filas.sort((a, b) -> (int) a[0] - (int) b[0]);

        modeloProductos.setRowCount(0);

        for (Object[] fila : filas) {
            modeloProductos.addRow(fila);
        }
    }
}